"use server"

import apiFetch, { ApiError, HANDLED_STATUS } from "@/lib/apiFetch";
import { ActionDataResult, ApiDataResponse } from "@/types/api";
import { revalidatePath } from "next/cache";
import { getCookie } from "@/lib/token";

export default async function newLikeAction<T>({
  postId,
  commentId
} : {
  postId?: string,
  commentId?: string
}): Promise<ActionDataResult<T>>{
  const token = await  getCookie({cookie_name: "stackup_token"});

  const full_endpoint = postId
    ? `/posts/${postId}/like`
    : `/comments/${commentId}/like`;

  try {
    const res =  await apiFetch<ApiDataResponse<T>>({
      endpoint: full_endpoint, 
      options: {method: "POST"}, 
      token
    });
  
    if(res.ok && postId){
      revalidatePath(`/posts/${postId}`);
    }
  
    return res;
    
  } catch (error) {
    if (error instanceof ApiError && HANDLED_STATUS.includes(error.statusCode)) {
      return { ok: false, message: error.message };
    }
      
    throw error;
  }
}