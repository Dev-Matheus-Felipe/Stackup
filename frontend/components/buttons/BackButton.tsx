"use client"

import { useRouter } from "next/navigation"

export default function BackButton({text, style, children} : {text: string, style: string, children?: React.ReactNode}){
  const router = useRouter();

  return (
    <button className={style}  onClick={() => router.back()}>
      {children}
      {text}
    </button>
  )
}