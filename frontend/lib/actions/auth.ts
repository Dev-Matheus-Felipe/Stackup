"use server"

import { LoginSchema, LoginSchemaType, RegisterSchema, RegisterSchemaType } from "../zod/authSchemas";
import apiFetch from "../apiFetch";
import { setCookie } from "../token";
import { ApiAuthResponse, AuthErros } from "@/types/api";
import { TokenType } from "@/types/token";

export async function authAction({
  data,
  type,

} : {
  data: RegisterSchemaType | LoginSchemaType,
  type: "register" | "login",

}): Promise<{status: number, ok: boolean, message: string, tokenType: TokenType | null, erros?: AuthErros}> {

  const validBody = (type == "register" ? RegisterSchema : LoginSchema).safeParse(data);

  if(validBody.error) {
    return {status: 401, ok: false, message: "Invalid credentials!", tokenType: null};
  }

  const options = {
    method: "POST",
    body: JSON.stringify(validBody.data),
  };

  const res = await apiFetch<ApiAuthResponse>({endpoint: `/auth/${type}`, options, token: null});


  if(res.ok && res.token){
    await setCookie({
      name: res.tokenType == "ACCESS" ? "stackup_token" : "stackup_code_verification", 
      token: res.token, 
      duration: res.tokenType == "ACCESS" ? 3600 * 8 : 60 * 5, 
    });
  }

  const {status, message, tokenType, erros} = res;
  
  return {
    ok: res.status == 200,
    status,
    message,
    tokenType,
    erros
  };
}