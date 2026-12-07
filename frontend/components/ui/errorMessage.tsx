"use client"

import Image from "next/image";
import { ArrowLeft, RotateCcw } from "lucide-react";
import { useRouter } from "next/navigation";

export default function ErrorMessage({title, message} : {title: string, message: string}){
  const router = useRouter();

  return (
    <div className="flex-1 flex items-start justify-center">
      <div className="max-w-200 w-full md:px-10 px-2 items-center md:gap-10 gap-5 rounded-lg flex flex-col">
        <div className="p-3 rounded-2xl border bg-(--surface)/80 border-(--border)">
          <Image  
            src={"/image.png"} 
            alt={"Error Image"}
            width={250} 
            height={250} 
            className="w-20"
          />
        </div>

        <div className="flex flex-col gap-2 items-center font-bold text-center">
          <h1 className="md:text-3xl text-lg">{title}</h1>
          <p className="font-medium text-sm text-(--muted)">{message}</p>
        </div>

        <div className="flex gap-5 font-medium">
          <button 
            className={`flex items-center gap-2 text-white bg-(--orange) md:px-4 px-3 rounded-md py-2.5 
            cursor-pointer hover:bg-(--orange-dark) max-md:text-sm`}
            onClick={() => window.location.reload()}
          >
            <RotateCcw size={16} />
            Try again
          </button>

          <button 
            className={`flex items-center gap-2 text-(--muted)  md:px-4 px-3 rounded-md py-2.5  cursor-pointer border 
            border-(--border) hover:border-(--opposite) hover:text-(--opposite) max-md:text-sm`}
            onClick={() => router.back()}
          >
            <ArrowLeft size={16}/>
            Go back
          </button>
        </div>
      </div>
    </div>
  )
}