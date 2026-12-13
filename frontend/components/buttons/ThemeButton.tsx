"use client"

import { Moon, Sun } from "lucide-react"
import { useTheme } from "next-themes";
import { useEffect, useState } from "react";
import { Skeleton } from "../ui/skeleton";

export default function ThemeButton({style} : {style?: string}){
  const [mounted, setMounted] = useState(false);
  const {theme, setTheme} = useTheme();

  useEffect(() => setMounted(true), []);

  if (!mounted){
    return (
      <Skeleton  
        className={`bg-(--loading-color) h-9.5 w-9.5 flex items-center justify-center 
        rounded-md cursor-pointer`} 
      />
    )
  }
  
  const ThemeIcon = theme == "light" ? Moon : Sun;

  return (
    <button 
      className={`border border-(--border) h-9.5 w-9.5 flex items-center justify-center rounded-md cursor-pointer hover:border-(--orange-dark) group ${style}`} 
      onClick={() => setTheme(prev => prev == "dark" ? "light" : "dark")}
    >
      <ThemeIcon size={18} className="group-hover:text-(--orange-dark)" />
    </button>
  )
}