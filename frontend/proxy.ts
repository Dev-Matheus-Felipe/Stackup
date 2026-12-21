import { NextRequest, NextResponse } from "next/server";

export default function proxy(req: NextRequest) {
    const token = req.cookies.get("stackup_token")?.value;
    const code_token = req.cookies.get("stackup_code_verification")?.value;
    const { pathname } = req.nextUrl;

    if (pathname.startsWith("/auth") && token) {
        return NextResponse.redirect(new URL("/", req.url));
    }

    if (pathname.startsWith("/auth/code-verification") && !code_token) {
        return NextResponse.redirect(new URL("/auth", req.url));
    }

    // Usuário não autenticado não acessa páginas privadas
    if (!pathname.startsWith("/auth") && !token) {
        return NextResponse.redirect(new URL("/auth", req.url));
    }

    return NextResponse.next(); 
}

export const config = {
    matcher: [
        '/((?!_next/|favicon.ico|.*\\.(?:svg|png|jpg|jpeg|gif|webp|ico)$).*)',
    ],
};