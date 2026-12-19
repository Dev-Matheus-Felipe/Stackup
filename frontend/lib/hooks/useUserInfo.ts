"use client"

import { UserInfoContext } from "@/components/providers/UserProvider"
import { useContext } from "react"

export default function useUserInfo(){
  const context = useContext(UserInfoContext);

  if(!context) throw new Error("SL");

  return {
    id: context.userId
  };
}