import z from "zod";

export const CommentSchema = z.object({
    body: z.string().min(10, "Too short!").max(250, "Max Length: 250!")
})


export type CommentSchemaType = z.infer<typeof CommentSchema>;