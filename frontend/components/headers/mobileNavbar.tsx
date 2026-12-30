"use client"

import { FolderHeart, House, Link, LogOutIcon, MonitorIcon, MoonIcon, PaletteIcon, Plus, Sun, SunIcon, Tag, Trophy, User } from "lucide-react";
import { Button } from "../ui/button";
import { Avatar, AvatarFallback, AvatarImage } from "../ui/avatar";

import {
  DropdownMenu,
  DropdownMenuCheckboxItem,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuPortal,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuSeparator,
  DropdownMenuShortcut,
  DropdownMenuSub,
  DropdownMenuSubContent,
  DropdownMenuSubTrigger,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { useEffect, useState } from "react";
import { useTheme } from "next-themes";
import { Skeleton } from "../ui/skeleton";
import { useRouter } from "next/navigation";

export default function MobileNavbar({avatar, userName} : {avatar: string, userName: string}){
  const [mounted, setMounted] = useState(false);
  const {theme, setTheme} = useTheme();

  const router = useRouter();

  useEffect(() => setMounted(true), []);

  if (!mounted){
    return (
      <Skeleton className={"w-9.5 h-9.5 rounded-full bg-(--loading-color) md:hidden"} />
    )
  }

  return (
    <div className="md:hidden items-center flex">
      <DropdownMenu>
        <DropdownMenuTrigger
          render={
            <Button variant="ghost" size="icon" className="rounded-full">
              <Avatar className={"es:w-9.5 w-8 es:h-9.5 h-8"}>
                { avatar.startsWith("https://") &&
                  <AvatarImage
                      src={avatar} 
                      alt={userName} 
                    />
                }

                <AvatarFallback className={!avatar.startsWith("https://")  ? avatar : ""}>
                  {userName.split("-")[0][0] + (userName.split("-")[1]?.[0] ?? "")}
                </AvatarFallback>
              </Avatar>
            </Button>} 
          />

        <DropdownMenuContent className="w-40 mt-2 bg-(--surface) ring-(--border)">

          <DropdownMenuGroup className={"gap-2 flex flex-col"}>
            <DropdownMenuLabel className={"text-(--muted)"}>Navegation</DropdownMenuLabel>

            <DropdownMenuSub>
              <DropdownMenuCheckboxItem>
                <House />
                Home
              </DropdownMenuCheckboxItem>

            </DropdownMenuSub>
            
            <DropdownMenuCheckboxItem>
              <FolderHeart />
              Collections
            </DropdownMenuCheckboxItem>

            <DropdownMenuCheckboxItem>
              <Tag />
              Tags
            </DropdownMenuCheckboxItem>


            <DropdownMenuCheckboxItem>
              <Plus />
              Ask a question
            </DropdownMenuCheckboxItem>

            <DropdownMenuCheckboxItem>
              <Trophy />
              Ranks
            </DropdownMenuCheckboxItem>
          </DropdownMenuGroup>

          <DropdownMenuSeparator className={"bg-(--border)"} />

          <DropdownMenuGroup className={"gap-2 flex flex-col"}>
            <DropdownMenuLabel className={"text-(--muted)"}>Preferences</DropdownMenuLabel>

            <DropdownMenuSub>
              <DropdownMenuSubTrigger>
                <PaletteIcon />
                Theme
              </DropdownMenuSubTrigger>

              <DropdownMenuPortal>
                <DropdownMenuSubContent sideOffset={20} className={"ring-(--border) bg-(--surface)"}>
                  <DropdownMenuGroup className={"gap-2 flex flex-col"}>
                    <DropdownMenuLabel className={"text-(--muted)"}>Appearance</DropdownMenuLabel>
                    <DropdownMenuRadioGroup
                      value={theme}
                      onValueChange={setTheme}
                    >
                      <DropdownMenuRadioItem value="light">
                        <SunIcon />
                        Light
                      </DropdownMenuRadioItem>
                      <DropdownMenuRadioItem value="dark">
                        <MoonIcon />
                        Dark
                      </DropdownMenuRadioItem>
                      <DropdownMenuRadioItem value="system">
                        <MonitorIcon />
                        System
                      </DropdownMenuRadioItem>
                    </DropdownMenuRadioGroup>
                  </DropdownMenuGroup>
                </DropdownMenuSubContent>
              </DropdownMenuPortal>
            </DropdownMenuSub>
            
          <DropdownMenuItem onClick={() => router.push("/me")}>
            <User />
            Profile
          </DropdownMenuItem>

            <DropdownMenuSeparator className={"bg-(--border)"} />

              <DropdownMenuGroup>
                <DropdownMenuItem className={"text-red-600"}>
                  <LogOutIcon />
                  Sign Out
                  <DropdownMenuShortcut>⇧⌘Q</DropdownMenuShortcut>
                </DropdownMenuItem>
              </DropdownMenuGroup>

          </DropdownMenuGroup>
          
        </DropdownMenuContent>
      </DropdownMenu>

    </div>
  );  
}