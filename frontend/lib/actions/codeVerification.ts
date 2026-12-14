"use server"

import { ApiAuthResponse } from "@/types/api";
import apiFetch from "../apiFetch";
import { CodeVerificationSchema, CodeVerificationSchemaType } from "../zod/codeVerificationSchema";
import { getCookie, setCookie } from "../token";
import { TokenType } from "@/types/token";

export async function CodeVerificationAction({data} : {data: CodeVerificationSchemaType})
  : Promise<{status: number, ok: boolean, message: string, tokenType: TokenType | null}> {

  const validBody = CodeVerificationSchema.safeParse(data);
  
  if(validBody.error){
    return {status: 401, ok: false, message: "Invalid code!", tokenType: null};
  }

  const options = {
    method: "POST",
    body: JSON.stringify({code: validBody.data.code ?? ""})
  }

  const token = await getCookie({cookie_name: "stackup_code_verification"});

  const res = await apiFetch<ApiAuthResponse>({endpoint: "/auth/code-verification", options, token});

  if(res.ok && res.token){
    await setCookie({
      name: res.tokenType == "ACCESS" ? "stackup_token" : "stackup_code_verification", 
      token: res.token, 
      duration: res.tokenType == "ACCESS" ? 3600 * 8 : 60 * 5, 
    });
  }

  const {status, message, tokenType} = res;
  
  return {
    ok: res.status == 200,
    status,
    message,
    tokenType,
  };
}


export async function SendNewCode(): Promise<{ok: boolean, status: number, message: string}>{
  const token = await getCookie({cookie_name: "stackup_code_verification"});

  const res = await apiFetch<ApiAuthResponse>({endpoint: "/auth/new-code", options: {method: "POST"}, token});
  
  if(res.ok && res.token){
    await setCookie({name: "stackup_code_verification", token: res.token, duration: 60 * 5});
  }

  const {status, message} = res;

  return {
    ok: res.status == 200,
    status,
    message
  }
}