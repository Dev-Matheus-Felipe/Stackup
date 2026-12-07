import z from "zod";

export const CommentSchema = z.object({
    body: z.string().min(10, "Too short!").max(1000, "Max Length: 1000!")
})


export type CommentSchemaType = z.infer<typeof CommentSchema>;