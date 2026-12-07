"use server"

import { LoginSchema, LoginSchemaType, RegisterSchema, RegisterSchemaType } from "../zod/authSchemas";
import apiFetch from "../apiFetch";
import { setToken } from "../token";
import { ApiAuthResponse } from "@/types/api";

export async function authAction({
  data,
  type,

} : {
  data: RegisterSchemaType | LoginSchemaType,
  type: "register" | "login",

}): Promise<{ok: boolean, message: string}> {

  const validBody = (type == "register" ? RegisterSchema : LoginSchema).safeParse(data);

  if(validBody.error) {
    return {ok: false, message: "Invalid credentials!"};
  }

  const options = {
    method: "POST",
    body: JSON.stringify(validBody.data),
  };

  const res = await apiFetch<ApiAuthResponse>({endpoint: `/auth/${type}`, options, token: null});
  
  if(res.success && res.token){
    await setToken({token: res.token});
  }
  
  return {
    ok: res.success,
    message: res.message,
  };
}