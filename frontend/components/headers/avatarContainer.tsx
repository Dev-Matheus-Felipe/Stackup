import { Avatar, AvatarFallback, AvatarImage } from "../ui/avatar";

import Link from "next/link";
import ThemeButton from "../buttons/ThemeButton";
import MobileNavbar from "./mobileNavbar";
import { Plus } from "lucide-react";
import HomeAvatarLoading from "../loadings/home/avatar";

export default function AvatarContainer({avatar, userName} : {avatar: string, userName: string}){
  return (
    <>
      {/* DESKTOP */}
      <div className="items-center gap-5 md:flex hidden">
        <ThemeButton />

        <Link 
          href={"/question"} 
          className="bg-(--orange) text-white h-9.5 px-3 cursor-pointer hover:bg-(--orange-dark) rounded text-sm flex items-center gap-1"
        >
          <Plus size={18} />
          Ask a question
        </Link>

        <Link className="rounded-full cursor-pointer" href={"/profile"}>
          <Avatar className={"w-10 h-10 hover:opacity-60"}>
            { avatar.startsWith("https://") &&
               <AvatarImage
                  src={avatar} 
                  alt={userName} 
                  
                />
            }

            <AvatarFallback className={!avatar.startsWith("https://")  ? avatar : ""}>
              {userName.split("-")[0][0]  + (userName.split("-")[1]?.[0] ?? "")}
            </AvatarFallback>
          </Avatar>
        </Link>
      </div>

      {/* MOBILE */}
      <MobileNavbar avatar={avatar} userName={userName}  />
    </>
  )
}