import z from "zod";

export const QuestionSchema = z.object({
    title: z.string().min(10, "Too short!").max(100, "Title way too big!"),
    description: z.string(),
    tags: z.array(
        z.object({
        id: z.string(),
        name: z.string(),
        })
    )
})

export type QuestionSchemaType = z.infer<typeof QuestionSchema>;