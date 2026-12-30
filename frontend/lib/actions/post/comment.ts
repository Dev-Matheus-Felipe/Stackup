"use server"

import { CommentSchema, CommentSchemaType } from "../../zod/commentSchema";
import apiFetch, { ApiError, HANDLED_STATUS } from "../../apiFetch";
import { ApiResponse } from "@/types/api";
import { getCookie } from "../../token";
import { MyToken } from "@/types/token";
import { jwtDecode } from "jwt-decode";
import { updateTag } from "next/cache";

export async function newCommentAction({data, postId} : {data: CommentSchemaType, postId: number}): Promise<ApiResponse> {
  const validData = CommentSchema.safeParse(data);

  if(validData.error){
    return { ok: false, message: validData.error.message };
  }

  const token = await getCookie({cookie_name: "stackup_token"});

  const options: RequestInit = {
    method: "POST",
    body: JSON.stringify(validData.data)
  }

  try {
    const res = await apiFetch<ApiResponse>({endpoint: `/comments/posts/${postId}`, options, token});

    if(token){
      const data = jwtDecode<MyToken>(token);
      updateTag(`user-${data.sub}`);
    }

    return res;

  } catch (error) {
    if (error instanceof ApiError && HANDLED_STATUS.includes(error.statusCode)) {
      return { ok: false, message: error.message };
    }
    
    throw error;
  }
}