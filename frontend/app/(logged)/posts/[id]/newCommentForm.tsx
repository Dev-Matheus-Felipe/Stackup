"use client"

import { newCommentAction } from "@/lib/actions/post/comment";
import { CommentSchema, CommentSchemaType } from "@/lib/zod/commentSchema";
import { zodResolver } from "@hookform/resolvers/zod";
import { useQueryClient } from "@tanstack/react-query";
import { useForm } from "react-hook-form"

export default function NewCommentForm({postId} : {postId: string}){
  const queryClient = useQueryClient();
  
  const {
    register,
    handleSubmit,
    formState: {errors, isSubmitting},
    resetField
  } = useForm({
    resolver: zodResolver(CommentSchema),
    defaultValues: {
      body: ""
    }
  });

  async function handleNewComment(data: CommentSchemaType){
    const res = await newCommentAction({data, postId: parseInt(postId)});
    console.log(res);
    
    if(res.ok){
      resetField("body");

      for(const options of [["home", "posts"], [`post-${postId}`], ["posts", postId, "comments"]]){
        queryClient.invalidateQueries({ queryKey: options });
      }
    }
  }
  
  return (
    <form className="w-full rounded sm:p-3" onSubmit={handleSubmit(handleNewComment)}>
      <label className="mb-3 block text-sm font-semibold text-white pb-3">
        Your Response
      </label>

      <textarea
        placeholder="Compartilhe uma resposta clara e objetiva..."
        {...register("body")}
        className={`w-full min-h-26.25 rounded-lg border border-(--border) bg-(--surface) p-3 text-sm text-white
        placeholder:text-gray-500 outline-none transition focus:border-orange-500 resize-none`}
      />

      { errors.body && 
        <p className="text-sm mt-3 text-red">{errors.body.message}</p>
      }

      <div className="mt-3 flex items-center justify-between gap-4">
        <p className="text-xs text-gray-400">
          Use exemplos e explique o raciocínio por trás da sua solução.
        </p>

        <button
          type="submit"
          disabled={isSubmitting}
          className="shrink-0 rounded bg-(--orange) px-4 py-2.5 text-xs font-bold text-white transition hover:bg-(--orange-dark) cursor-pointer"
        >
          {isSubmitting ? "..." : "Confirm"}
        </button>

      </div>
    </form>
  )
}