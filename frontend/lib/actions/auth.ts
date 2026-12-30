"use server"

import { LoginSchema, LoginSchemaType, RegisterSchema, RegisterSchemaType } from "../zod/authSchemas";
import apiFetch, { ApiError, HANDLED_STATUS } from "../apiFetch";
import { ApiAuthResponse } from "@/types/api";
import { setCookie } from "../token";

export async function authAction({
  data,
  type,

} : {
  data: RegisterSchemaType | LoginSchemaType,
  type: "register" | "login",

}): Promise<Omit<ApiAuthResponse, "access_token">> {

  const validBody = (type == "register" ? RegisterSchema : LoginSchema).safeParse(data);

  if(validBody.error) {
    return { ok: false, message: "Invalid credentials.", tokenType: null };
  }

  const options = {
    method: "POST",
    body: JSON.stringify(validBody.data),
  };

  try {
    const apiRes = await apiFetch<ApiAuthResponse>({endpoint: `/auth/${type}`, options, token: null});
  
    await setCookie({
      name: apiRes.tokenType == "ACCESS" ? "stackup_token" : "stackup_code_verification", 
      duration: apiRes.tokenType == "ACCESS" ? 3600 * 8 : 60 * 5, 
      token: apiRes.access_token, 
    });

    if(apiRes.refreshToken && type == "login"){
      await setCookie({ name: "stackup_refresh_token", token: apiRes.refreshToken, duration: 3600 * 24 * 30 });
    }
    
    const { access_token, ...res } = apiRes;
    return res;

  } catch (error) {
    if (error instanceof ApiError && HANDLED_STATUS.includes(error.statusCode)) {
      return { ok: false, message: error.message, tokenType: null };
    }
    
    throw error;
  }
}