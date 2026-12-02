"use server"

import apiFetch from "../apiFetch";
import { getToken } from "../token";
import { QuestionSchema, QuestionSchemaType } from "../zod/questionSchema";

export async function NewQuestionAction({data} : {data: QuestionSchemaType}): Promise<{ok: boolean, message: string}> {
    const validData = QuestionSchema.safeParse(data);

    if(validData.error){
        return {ok: false, message: validData.error.message};
    }

    const token = await getToken();

    const options: RequestInit = {
        method: "POST",
        body: JSON.stringify(validData.data)
    }

    const res = await apiFetch<{success: boolean, message: string}>({endpoint: "/posts/new", options, token});
    
    return {ok: res.success, message: res.message};
}