import { NextRequest, NextResponse } from "next/server";

const API_URL = process.env.API_URL;
const API_PORT = process.env.API_PORT;
const IS_PROD = process.env.NODE_ENV === "production";

const API_BASE_URL = API_PORT ? `http://${API_URL}:${API_PORT}` : API_URL;

function isTokenExpired(token: string): boolean {
  try {
    const payload = JSON.parse(
      Buffer.from(token.split(".")[1], "base64url").toString()
    );
    return payload.exp * 1000 < Date.now() + 30_000;
  } catch {
    return true;
  }
}

function redirectToAuthAndClearCookies(req: NextRequest) {
  const res = NextResponse.redirect(new URL("/auth", req.url));
  res.cookies.delete("stackup_token");
  res.cookies.delete("stackup_refresh_token");
  return res;
}

export async function proxy(req: NextRequest) {
  const accessToken = req.cookies.get("stackup_token")?.value;
  const pendingToken = req.cookies.get("stackup_code_verification")?.value;
  const refreshToken = req.cookies.get("stackup_refresh_token")?.value;

  const hasValidAccessToken = Boolean(accessToken && !isTokenExpired(accessToken));
  const { pathname } = req.nextUrl;

  // Rotas públicas de autenticação
  if (pathname.startsWith("/auth")) {
    if (hasValidAccessToken) {
      return NextResponse.redirect(new URL("/", req.url));
    }

    if (pathname.startsWith("/auth/code-verification") && !pendingToken) {
      return NextResponse.redirect(new URL("/auth", req.url));
    }

    return NextResponse.next();
  }

  // Rotas privadas: se o access_token não existe ou expirou, tenta refresh
  if (!hasValidAccessToken) {
    if (!refreshToken) {
      return redirectToAuthAndClearCookies(req);
    }

    try {
      const apiRes = await fetch(`${API_BASE_URL}/auth/refresh-token`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Cookie: `refresh_token=${refreshToken}`,
        },
      });

      if (!apiRes.ok) {
        return redirectToAuthAndClearCookies(req);
      }

      const data = await apiRes.json();
      const newAccessToken: string | undefined = data?.access_token;

      if (!newAccessToken) {
        return redirectToAuthAndClearCookies(req);
      }

      // Atualiza o cookie na requisição para os Server Components já receberem o novo token
      req.cookies.set("stackup_token", newAccessToken);

      const res = NextResponse.next({
        request: {
          headers: new Headers(req.headers),
        },
      });

      res.cookies.set("stackup_token", newAccessToken, {
        httpOnly: true,
        secure: IS_PROD,
        sameSite: "lax",
        path: "/",
        maxAge: 3600 * 8,
      });

      return res;

    } catch {
      return redirectToAuthAndClearCookies(req);
      
    }
  }

  return NextResponse.next();
}

export const config = {
  matcher: [
    "/((?!_next/|api/|favicon.ico|.*\\.(?:svg|png|jpg|jpeg|gif|webp|ico)$).*)",
  ],
};