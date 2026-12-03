"use client"

import DynamicCodeEditor from "@/components/codeEditor/dynamicCodeEditor"
import { Avatar, AvatarFallback } from "@/components/ui/avatar"
import { Bookmark, Clock4, Heart, Link as LinkIcon  } from "lucide-react"
import Link from "next/link"

export default function MainContent({postId} : {postId: string}){

  return (
    <main className="w-full flex flex-col gap-10">
      
      {/* POST */}
      <div className="flex flex-col w-full gap-5 es:p-7 p-5 rounded border border-(--border) bg-(--surface)">

        {/* HEADER */}
        <div className="w-full flex flex-col border-b border-(--border) pb-5">

          <div className="flex gap-3 items-center w-full relative">
            {/* TAGS */}
            <p className="text-(--orange-dark) px-3.5 py-1 rounded bg-(--orange)/20 text-xs font-bold">Tag 1</p>
            <p className="text-(--orange-dark) px-3.5 py-1 rounded bg-(--orange)/20 text-xs font-bold">Tag 2</p>
            <p className="text-(--orange-dark) px-3.5 py-1 rounded bg-(--orange)/20 text-xs font-bold">Tag 3</p>
            
            <Bookmark 
              size={21} 
              className="hover:text-(--orange) hover:fill-(--orange) cursor-pointer absolute right-2 top-1/2 -translate-y-1/2" 
            />

            <Heart 
              size={21} 
              className="hover:text-red-500 hover:fill-red-500 cursor-pointer absolute right-10 top-1/2 -translate-y-1/2" 
            />
          </div>

          <h1 className="lg:text-2xl font-bold mt-6 mb-2">How does create login with both oauth2 and credentials with spring boot?</h1>

          <div className="flex items-cneter gap-5">
            <div className="flex items-center gap-2">
              <Clock4 size={14} color="var(--muted)" />
              <p className="text-(--muted) text-sm">Asked 4 days ago</p>
            </div>

            <div className="flex items-center gap-2">
              <Heart size={14} color="var(--muted)" />
              <p className="text-(--muted) text-sm">163 Likes</p>
            </div>
          </div>
        </div>

        {/* BODY */}
        <div>
          Lorem ipsum dolor sit amet, consectetur adipiscing elit. Mauris sit amet mauris nec felis suscipit ultricies ut nec mi. 
          Etiam cursus vitae felis nec tincidunt. Vivamus pellentesque facilisis felis. Phasellus lorem quam, 
          viverra quis elit ac, condimentum rutrum mi. Nunc eget est consequat, pretium augue non, 
          pulvinar diam. Integer vestibulum sapien ligula, et consectetur ex faucibus vitae. 
          Mauris blandit ultricies eros a consectetur. Aliquam sed neque at ipsum ullamcorper finibus eget id orci. Curabitur 
          quis odio urna.
        </div>

        <DynamicCodeEditor value="console.log('hello')" readonly={true} onChange={() => {}} />


        {/* FOOT */}
        <div className="flex items-center justify-between w-full pt-5 border-t border-(--border)">
          <div className="flex items-start gap-5">
            <Link className="rounded-full cursor-pointer" href={"/profile"}>
              <Avatar className={"w-10 h-10 hover:opacity-60"}>
                {  /*avatar.startsWith("https://") &&
                  <AvatarImage
                      src={avatar} 
                      alt={userName} 
                      
                    /> */
                }

                <AvatarFallback className={"bg-purple-500"}>
                  {/*userName.split("-")[0][0]  + (userName.split("-")[1]?.[0] ?? "")*/} F
                </AvatarFallback>
              </Avatar>
            </Link>

            <div className="flex flex-col text-(--muted) text-xs">
              <p>Asked by</p>
              <h2 className="text-(--opposite) text-sm pb-1">Final Boss</h2>
              <p>535 reputarion</p>
            </div>
          </div>

          <div className="flex items-center gap-2 text-(--muted) text-sm hover:text-(--orange) cursor-pointer">
            <LinkIcon size={16} />
            <p>Share</p>
          </div>
        </div>
      </div>

      {/* COMMENTS */}
      <div>
        <h1 className="mb-5 font-semibold">1 Response</h1>
        
        <div className="bg-(--surface) border border-(--border) p-7 flex flex-col gap-4">
  
          <div className="flex items-center justify-between w-full pb-5 border-b border-(--border) relative">
            <div className="flex items-start gap-5">
              <Link className="rounded-full cursor-pointer" href={"/profile"}>
                <Avatar className={"w-10 h-10 hover:opacity-60 after:border-0"}>
                  {  /*avatar.startsWith("https://") &&
                    <AvatarImage
                        src={avatar} 
                        alt={userName} 
                        
                      /> */
                  }

                  <AvatarFallback className={"bg-black"}>
                    {/*userName.split("-")[0][0]  + (userName.split("-")[1]?.[0] ?? "")*/} F
                  </AvatarFallback>
                </Avatar>
              </Link>

              <div className="flex flex-col text-(--muted) text-xs">
                <h2 className="text-(--opposite) text-sm pb-1">Fake Final Boss</h2>
                <p>535 reputarion</p>
              </div>
            </div>

            <Heart 
              size={16} 
              className="hover:text-red-500 hover:fill-red-500 cursor-pointer absolute right-2 top-0" 
            />
          </div>

          <p className="text-sm">
            Lorem ipsum dolor sit amet, consectetur adipiscing elit. Mauris sit amet mauris nec felis suscipit ultricies ut nec mi. 
            Etiam cursus vitae felis nec tincidunt. Vivamus pellentesque facilisis felis. Phasellus lorem quam, 
            viverra quis elit ac, condimentum rutrum mi. Nunc eget est consequat, pretium augue non, 
            pulvinar diam. Integer vestibulum sapien ligula, et consectetur ex faucibus vitae. 
            Mauris blandit ultricies eros a consectetur. Aliquam sed neque at ipsum ullamcorper finibus eget id orci. Curabitur 
            quis odio urna.
          </p>
        </div>

        
      </div>

      {/* COMMENT FORM */}
      <div className="w-full rounded border-t pt-5 border-(--border)">
        <label className="mb-3 block text-sm font-semibold text-white pb-3">
          Your Response
        </label>

        <textarea
          placeholder="Compartilhe uma resposta clara e objetiva..."
        
          className={`w-full min-h-26.25 rounded-lg border border-(--border) bg-(--surface) p-3 text-sm text-white
          placeholder:text-gray-500 outline-none transition focus:border-orange-500 resize-none`}
        />

        <div className="mt-3 flex items-center justify-between gap-4">
          <p className="text-xs text-gray-400">
            Use exemplos e explique o raciocínio por trás da sua solução.
          </p>

          <button
            className="shrink-0 rounded bg-(--orange) px-4 py-2.5 text-xs font-bold text-white transition hover:bg-(--orange-dark) cursor-pointer"
          >
            Confirm
          </button>

        </div>

      </div>
    </main>
  )
}