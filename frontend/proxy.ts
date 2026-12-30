import { NextRequest, NextResponse } from "next/server";

const API_URL = process.env.API_URL;
const API_PORT = process.env.API_PORT;
const NODE_ENV = process.env.NODE_ENV;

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

export async function proxy(req: NextRequest) {
    const access_token = req.cookies.get("stackup_token")?.value;
    const pending_token = req.cookies.get("stackup_code_verification")?.value;
    const refresh_token = req.cookies.get("stackup_refresh_token")?.value;
    
    const { pathname } = req.nextUrl;

    if (pathname.startsWith("/auth") && access_token) {
        return NextResponse.redirect(new URL("/", req.url));
    }

    if (pathname.startsWith("/auth/code-verification") && !pending_token) {
        return NextResponse.redirect(new URL("/auth", req.url));
    }

    // Usuário não autenticado não acessa páginas privadas
    if (!pathname.startsWith("/auth") && !access_token) {
        if(!refresh_token || isTokenExpired(refresh_token)){
            return NextResponse.redirect(new URL("/auth", req.url));
        }

        try {
            const apiRes = await fetch(`http://${API_URL}:${API_PORT}/auth/refresh_token`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                Cookie: `refresh_token=${refresh_token}`
            }
        });

        if(!apiRes.ok){
            req.cookies.delete("stackup_token");
            req.cookies.delete("stackup_refresh_token");

            return NextResponse.redirect(new URL("/auth", req.url));
        }

        const data = await apiRes.json();
        const access_token = data.token;
        
        req.cookies.set("stackup_token", access_token);

        const res = NextResponse.next({
            request: {
                headers: new Headers(req.headers),
            },
        });

        res.cookies.set("stackup_token", access_token, {
            httpOnly: true,
            secure: process.env.NODE_ENV === "production",
            sameSite: "lax",
            path: "/",
            maxAge: 3600 * 8,
        });

        return res;

        } catch (error) {
            return NextResponse.redirect(new URL("/auth", req.url));    
        }
    }

    return NextResponse.next(); 
}

export const config = {
    matcher: [
        '/((?!_next/|favicon.ico|.*\\.(?:svg|png|jpg|jpeg|gif|webp|ico)$).*)',
    ],
};