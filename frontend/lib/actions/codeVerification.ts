"use server"

import { CodeVerificationSchema, CodeVerificationSchemaType } from "../zod/codeVerificationSchema";
import apiFetch, { ApiError, HANDLED_STATUS } from "../apiFetch";
import { ApiAuthResponse, ApiResponse } from "@/types/api";
import { deleteCookie, getCookie, setCookie } from "../token";

export async function CodeVerificationAction({data} : {data: CodeVerificationSchemaType})
  : Promise<Omit<ApiAuthResponse, 'access_token'>> {

  const validBody = CodeVerificationSchema.safeParse(data);
  
  if(validBody.error){
    return {ok: false, message: "Invalid code!", tokenType: null};
  }

  const options = {
    method: "POST",
    body: JSON.stringify({code: validBody.data.code ?? ""})
  }

  const token = await getCookie({cookie_name: "stackup_code_verification"});

  try {
    const apiRes = await apiFetch<ApiAuthResponse>({endpoint: "/auth/code-verification", options, token});

    if(apiRes.refreshToken){
      await Promise.all([
        setCookie({
          name: apiRes.tokenType == "ACCESS" ? "stackup_token" : "stackup_code_verification", 
          duration: apiRes.tokenType == "ACCESS" ? 3600 * 8 : 60 * 5, 
          token: apiRes.access_token, 
        }),
        
        setCookie({ name: "stackup_refresh_token", token: apiRes.refreshToken, duration: 3600 * 24 * 30 }),
        deleteCookie({name: "stackup_code_verification"}),
      ]); 
    }

    const { access_token, refreshToken, ...res } = apiRes;
    return res;

  } catch (error) {
    if(error instanceof ApiError && HANDLED_STATUS.includes(error.statusCode)){
      return { ok: false, message: error.message, tokenType: null };
    }

    throw error;
  }
}


export async function SendNewCode(): Promise<ApiResponse>{
  const token = await getCookie({cookie_name: "stackup_code_verification"});

  try {
    const apiRes = await apiFetch<ApiAuthResponse>({endpoint: "/auth/new-code", options: {method: "POST"}, token});
  
    if(apiRes.ok && apiRes.access_token){
      await setCookie({name: "stackup_code_verification", token: apiRes.access_token, duration: 60 * 5});
    }

    const { access_token, tokenType, ...res } = apiRes;
    return res;

  } catch (error) {
    if(error instanceof ApiError && HANDLED_STATUS.includes(error.statusCode)){
      return { ok: false, message: error.message };
    }

    throw error;
  }
}