"use client"

import { getData } from "@/lib/actions/main";
import { NewQuestionAction } from "@/lib/actions/question";
import { QuestionSchema, QuestionSchemaType } from "@/lib/zod/questionSchema";
import { TopTag } from "@/types/tags";
import { zodResolver } from "@hookform/resolvers/zod";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { Send, X } from "lucide-react";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form"
import { toast } from "sonner";
import DynamicCodeEditor from "../codeEditor/dynamicCodeEditor";
import { ApiDataResponse } from "@/types/api";
import { Skeleton } from "../ui/skeleton";

export default function QuestionForm(){
  const queryClient = useQueryClient();

  const [filter, setFilter] = useState<string>("");

  const {
    register,
    handleSubmit,
    control,
    formState: {errors},
    watch,
    setValue,
    reset

  } = useForm({
    resolver: zodResolver(QuestionSchema),
    defaultValues: {
      tags: [],
      codeType: "javascript"
    }
  });
  
  const {data: res, isLoading} = useQuery({
    queryKey: ["all-tags"],
    queryFn: () => getData<ApiDataResponse<TopTag[]>>({endpoint: "/tags/tops"}) 
  });


  
  const selected_tags = watch("tags") ?? [];

  // tags 
  const tags = res?.data;
  const tags_filtered = tags?.filter(tag => tag.name.toLowerCase().includes(filter.toLowerCase())) ?? [];

  async function handleInsertQuestion(data: QuestionSchemaType){
    const loading = toast.loading("Creating post...");
    
    const res = await NewQuestionAction({data});

    if(!res.success){
      toast.error("Something went wrong, please try again later!", {id: loading});
      return;
      
    }
      
    reset();

    toast.success(res.message, {id: loading});
    queryClient.invalidateQueries({ queryKey: ["home", "posts"] });
  }

  return (
    <form 
      className="max-w-270 w-full p-8 border border-(--border) bg-(--surface) rounded flex flex-col gap-10"
      onSubmit={handleSubmit(handleInsertQuestion)}
    > 

      {/* TITLE CONTAINER */}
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

        { errors.title &&
          <p className="text-red-500 text-sm mt-2">{errors.title.message}</p>
        }
      </div>

      {/* DESCRIPTION CONTAINER */}
      <div className="flex flex-col gap-1">
        <label htmlFor="body" className="font-semibold text-lg">Description</label>
        <p className="text-(--muted) text-sm">Explain what you tried, what you expected, and what happened.</p>

        <textarea 
          {...register("body")}
          id="body"
          placeholder="Describe your question with more details."
          className={`w-full text-sm resize-none h-40 max-es:text-xs rounded-md mt-3 outline-0 focus:border-2 p-3
          border border-(--border) bg-(--background)`}
        />

        { errors.body &&
          <p className="text-red-500 text-sm mt-2">{errors.body.message}</p>
        }
      </div>

      {/* CODE CONTAINER */}
      <div className="flex flex-col gap-1">
        <label htmlFor="code" className="font-semibold text-lg mb-3">Question code {`(optional)`}</label>

        <Controller
          name="code"
          control={control}
          rules={{
            required: "Insira seu código",
          }}
          render={({ field }) => (
            <DynamicCodeEditor
              value={field.value ?? ""}
              onChange={field.onChange}
              readonly={false}
            />
          )}
        />

        { errors.code &&
          <p className="text-red-500 text-sm mt-2">{errors.code.message}</p>
        }
      </div>

      {/* TAGS CONTAINER */}
      <div className="flex flex-col gap-1 relative">
        <label htmlFor="tags" className="font-semibold text-lg">Tags</label>
        <p className="text-(--muted) text-sm">Add up to 5 tags to describe what your question is about.</p>

        { isLoading
          ? <Skeleton className="w-full h-12 rounded bg-(--loading-color) mt-3" />
          
          : <input 
              type="text"
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
              id="tags"
              placeholder="Question's tags"
              autoComplete="off"
              className={`w-full text-sm h-12 rounded mt-3 outline-0 max-es:text-xs focus:border-2 px-4 
              border border-(--border) bg-(--background)`}
            />
        }

        <div 
          className={`flex flex-col gap-2 rounded p-2 rounded-t-none border border-(--border) mt-3 absolute w-full max-h-40 overflow-auto
          left-0 top-full bg-(--surface) ${(filter.length == 0 || !tags) && "hidden"}`}
        >
          { (filter.length > 0 && tags ) &&
              tags_filtered.length > 0 
                ? tags_filtered.map( tag => (
                  <div 
                    className="p-1.5 cursor-pointer hover:text-(--orange) text-sm" 
                    key={tag.id}
                    onClick={() => {
                        if (selected_tags.some(t => t.id === tag.id) || selected_tags.length > 3) return;

                        setValue("tags", [
                          ...selected_tags,
                          { name: tag.name, id: tag.id }
                        ]);

                        setFilter("");
                      }}
                  >
                    {tag.name}
                  </div>
                ))

              : <p className="text-(--muted) p-2 text-sm">None tags found.</p>
          }

          { errors.tags &&
          <p className="text-red-500 text-sm mt-2">{errors.tags.message}</p>
        }

        </div>
      </div>
      
      {/* FOOTER CONTAINER */}
      <div className="flex flex-col gap-5 w-full">
        <div className="w-full bg-(--border) h-0.5" />
        <div className="flex items-center s:justify-between max-s:flex-col justify-center w-full flex-wrap gap-5">
          <div className="flex gap-3 items-center">
            { selected_tags &&  selected_tags.map(({name, id}) => (
              <p key={id} className="text-(--orange) py-2 px-2.5 flex items-center gap-3 rounded bg-(--orange)/20 text-sm">
                {name}

                <X size={12} className="cursor-pointer" onClick={() => setValue("tags", selected_tags.filter(t => t.id != id))} />
              </p>
            ))}

             { errors.tags &&
                <p className="text-red-500 text-sm mt-2">{errors.tags.message}</p>
              }
          </div>

          <button 
            type="submit"
            className={`text-white bg-(--orange) max-s:w-full px-3 rounded py-3.5 w-fit text-sm hover:bg-(--orange-dark) cursor-pointer
            flex items-center gap-3`}
          >
            Publish Question
            <Send size={16} />  
          </button>
        </div>
      </div>
    </form>
  )
}