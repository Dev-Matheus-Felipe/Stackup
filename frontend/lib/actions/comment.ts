"use server"

import { updateTag } from "next/cache";
import apiFetch from "../apiFetch";
import { getToken, getTokenData } from "../token";
import { ApiResponse } from "@/types/api";
import { CommentSchema, CommentSchemaType } from "../zod/commentSchema";

export async function NewCommentAction({data, postId} : {data: CommentSchemaType, postId: number}): Promise<ApiResponse> {
    const validData = CommentSchema.safeParse(data);

    if(validData.error){
        return {success: false, message: validData.error.message};
    }

    const token = await getToken();

    const options: RequestInit = {
        method: "POST",
        body: JSON.stringify({body: validData.data.body, postId})
    }

    const res = await apiFetch<ApiResponse>({endpoint: "/comments/new", options, token});
    
    if(res.success){
        const data = await getTokenData();
        updateTag(`user-${data.sub}`);
    }

    return res;
}