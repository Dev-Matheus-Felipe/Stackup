"server-only"

import { jwtDecode } from "jwt-decode";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { MyToken } from "../types/token";

const NODE_ENV = process.env.NODE_ENV;

export async function getCookie({cookie_name} : {cookie_name: string}): Promise<string | null> {
	const c = await cookies();

	return c.get(cookie_name)?.value || null;
}

export async function setCookie({
	name,
	token,
	duration
} : {
	name: string,
	token: string,
	duration: number
}) {
	const c = await cookies();

	c.set(name, token, {
		httpOnly: true,
		sameSite: "lax",
		secure: NODE_ENV == "production" ? true : false,
		maxAge: duration,
		path: "/"
	});
}


export async function getTokenData({cookie_name} : {cookie_name: string}): Promise<MyToken> {
	const cookie = await getCookie({cookie_name});

	if(cookie == null) redirect("/auth");
	  
	return jwtDecode(cookie);
}