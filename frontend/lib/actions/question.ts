"use server"

import { updateTag } from "next/cache";
import apiFetch from "../apiFetch";
import { getCookie } from "../token";
import { QuestionSchema, QuestionSchemaType } from "../zod/questionSchema";
import { ApiResponse } from "@/types/api";
import { jwtDecode } from "jwt-decode";
import { MyToken } from "@/types/token";

export async function NewQuestionAction({data} : {data: QuestionSchemaType}): Promise<ApiResponse> {
    const validData = QuestionSchema.safeParse(data);

    if(validData.error){
        return {status: 400, ok: false, message: validData.error.message};
    }

    const token = await getCookie({cookie_name: "stackup_token"});

    const options: RequestInit = {
        method: "POST",
        body: JSON.stringify(validData.data)
    }

    const res = await apiFetch<ApiResponse>({endpoint: "/posts/new", options, token});
    
    if(res.ok && token){
        const data =  jwtDecode<MyToken>(token);

        for(const tag of ["topTags", "topPosts", `user-${data.sub}`]){
            updateTag(tag);
        }
    }

    return res;
}