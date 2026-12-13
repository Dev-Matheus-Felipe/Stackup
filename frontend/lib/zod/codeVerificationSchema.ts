import z from "zod";

export const CodeVerificationSchema = z.object({
    code: z.string().regex(/^\d{8}$/)
});


export type CodeVerificationSchemaType = z.infer<typeof CodeVerificationSchema>;