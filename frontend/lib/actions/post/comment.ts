"use server"

import { updateTag } from "next/cache";
import apiFetch from "../../apiFetch";
import { getCookie } from "../../token";
import { ApiResponse } from "@/types/api";
import { CommentSchema, CommentSchemaType } from "../../zod/commentSchema";
import { jwtDecode } from "jwt-decode";
import { MyToken } from "@/types/token";

export async function newCommentAction({data, postId} : {data: CommentSchemaType, postId: number}): Promise<ApiResponse> {
    const validData = CommentSchema.safeParse(data);

    if(validData.error){
        return {status: 400, ok: false, message: validData.error.message};
    }

    const token = await getCookie({cookie_name: "stackup_token"});

    const options: RequestInit = {
        method: "POST",
        body: JSON.stringify({body: validData.data.body, postId})
    }

    const res = await apiFetch<ApiResponse>({endpoint: "/comments/new", options, token});
    
    if(res.ok && token){
        const data = jwtDecode<MyToken>(token);
        updateTag(`user-${data.sub}`);
    }

    return res;
}