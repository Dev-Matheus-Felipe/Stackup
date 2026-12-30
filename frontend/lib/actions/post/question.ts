"use server"

import { QuestionSchema, QuestionSchemaType } from "@/lib/zod/questionSchema";
import apiFetch, { ApiError, HANDLED_STATUS } from "@/lib/apiFetch";
import { ApiResponse } from "@/types/api";
import { MyToken } from "@/types/token";
import { getCookie } from "@/lib/token";
import { jwtDecode } from "jwt-decode";
import { updateTag } from "next/cache";

export async function newQuestionAction({data} : {data: QuestionSchemaType}): Promise<ApiResponse> {
  const validData = QuestionSchema.safeParse(data);

  if(validData.error){
    return { ok: false, message: validData.error.message };
  }

  const token = await getCookie({cookie_name: "stackup_token"});

  const options: RequestInit = {
    method: "POST",
    body: JSON.stringify(validData.data)
  }

  try {
    const res = await apiFetch<ApiResponse>({endpoint: "/posts", options, token});
  
    if(res.ok && token){
      const data =  jwtDecode<MyToken>(token);

      for(const tag of ["topTags", "topPosts", `user-${data.sub}`]){
        updateTag(tag);
      }
    }

    return res;

  } catch (error) {
    if (error instanceof ApiError && HANDLED_STATUS.includes(error.statusCode)) {
      return { ok: false, message: error.message };
    }
        
    throw error;
  }

}