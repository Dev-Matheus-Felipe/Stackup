import z from "zod";

export const QuestionSchema = z.object({
    title: z.string().min(10, "Too short!").max(100, "Title way too big!"),
    body: z.string().min(15, "Min length: 15").max(250, "Too loong!"),
    code: z.string().max(1000, "Max length: 1000").optional(),
    codeType: z.string(),
    tags: z.array(
        z.object({
        id: z.number(),
        name: z.string(),
        })
    ).min(1, "There Must be at least one tag!").max(3, "Too many tags, max: 3!")
})

export type QuestionSchemaType = z.infer<typeof QuestionSchema>;