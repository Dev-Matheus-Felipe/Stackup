"use client"

import DynamicCodeEditor from "@/app/(logged)/question/dynamicCodeEditor";
import { QuestionSchema } from "@/lib/zod/questionSchema";
import { zodResolver } from "@hookform/resolvers/zod";
import { X } from "lucide-react";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form"

export default function QuestionForm(){
  const [tags, setTags] = useState(["CSS", "javascript"]);

  const {
    register,
    handleSubmit,
    control,
    formState: {errors},
    watch,
    setValue
  } = useForm({
    resolver: zodResolver(QuestionSchema)
  });

  const selected_tags = watch("tags");

  return (
    <form className="max-w-270 w-full p-8 border border-(--border) bg-(--surface) rounded flex flex-col gap-10">
      <div className="flex flex-col gap-1">
        <label htmlFor="title" className="font-semibold text-lg">Title</label>
        <p className="text-(--muted) text-sm">Be specific and imagine you're asking the question to another person.</p>

        <input 
          type="text"
          {...register("title")}
          id="title"
          placeholder="Ex: How to centralize a div with Grid CSS?"
          className="w-full text-sm h-12 max-es:text-xs rounded-md mt-3 outline-0 focus:border-2 px-4 border border-(--border) bg-(--background)"
        />
      </div>


      <div className="flex flex-col gap-1">
        <label htmlFor="code" className="font-semibold text-lg">Question details</label>
        <p className="text-(--muted) text-sm mb-3">Explain what you tried, what you expected, and what happened.</p>

        <Controller
          name="description"
          control={control}
          rules={{
            required: "Insira seu código",
          }}
          render={({ field }) => (
            <DynamicCodeEditor
              value={field.value}
              onChange={field.onChange}
            />
          )}
        />
      </div>

      <div className="flex flex-col gap-1">
        <label htmlFor="tags" className="font-semibold text-lg">Tags</label>
        <p className="text-(--muted) text-sm">Add up to 5 tags to describe what your question is about.</p>

        <input 
          type="text"
          id="tags"
          placeholder="Question's tags"
          className="w-full text-sm h-10 rounded-md mt-3 outline-0 max-es:text-xs focus:border-2 px-4 border border-(--border) bg-(--background)"
        />
      </div>

      <div className="flex flex-col gap-5 w-full">
        <div className="w-full bg-(--border) h-0.5" />
          
        <div className="flex items-center s:justify-between max-s:flex-col justify-center w-full flex-wrap gap-5">
          <div className="flex gap-3 items-center">
            { tags.map(tag => (
              <p key={tag} className="text-(--orange) py-1 px-2.5 flex items-center gap-3 rounded bg-(--orange)/20 text-sm">
                {tag}
                <X size={12} className="cursor-pointer" />
              </p>
            ))}
          </div>

          <button className="text-white bg-(--orange) max-s:w-full px-4 rounded py-2.5 w-fit text-sm hover:bg-(--orange-dark) cursor-pointer">
            Publish Question
          </button>
        </div>
      </div>
    </form>
  )
}