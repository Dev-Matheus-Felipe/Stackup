"use client"

import React, { createContext } from "react"


type UserInfoContextType = {
  userId: number
}

export const UserInfoContext = createContext<UserInfoContextType | null>(null);

export default function UserInfoProvider({children, userId} : {children: React.ReactNode, userId: number}){
  return (
    <UserInfoContext.Provider value={{userId}}>
      {children}
    </UserInfoContext.Provider>
  )
}