"use server"

import apiFetch from "@/lib/apiFetch";
import { getCookie } from "@/lib/token"
import { revalidatePath } from "next/cache";


export default async function newLikeAction<T>({
  postId,
  commentId
} : {
  postId?: string,
  commentId?: string
}): Promise<{status: number, ok: boolean, data: T}>{
  const token = await  getCookie({cookie_name: "stackup_token"});

  const full_endpoint = postId
    ? `/posts/${postId}/like`
    : `/comments/${commentId}/like`;

  const res =  await apiFetch<{status: number, ok: boolean, data: T}>({
    endpoint: full_endpoint, 
    options: {method: "POST"}, 
    token
  });

  if(res.ok && postId){
    revalidatePath(`/posts/${postId}`);
  }

  return res;
}