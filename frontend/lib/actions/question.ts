"use server"

import { updateTag } from "next/cache";
import apiFetch from "../apiFetch";
import { getToken, getTokenData } from "../token";
import { QuestionSchema, QuestionSchemaType } from "../zod/questionSchema";
import { ApiResponse } from "@/types/api";

export async function NewQuestionAction({data} : {data: QuestionSchemaType}): Promise<ApiResponse> {
    const validData = QuestionSchema.safeParse(data);

    if(validData.error){
        return {success: false, message: validData.error.message};
    }

    const token = await getToken();

    const options: RequestInit = {
        method: "POST",
        body: JSON.stringify(validData.data)
    }

    const res = await apiFetch<ApiResponse>({endpoint: "/posts/new", options, token});
    
    if(res.success){
        const data = await getTokenData();

        for(const tag of ["topTags", "topPosts", `user-${data.sub}`]){
            updateTag(tag);
        }
    }

    return res;
}