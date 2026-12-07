import BackButton from "@/components/buttons/BackButton";
import { ChevronLeft } from "lucide-react";
import MainContent from "./mainContent";
import { Suspense } from "react";

export default async function PostPage({params} : {params: Promise<{id: string}>}){
  
  return (
    <div className="min-h-full w-full flex flex-col lg:py-5 xl:px-10 justify-start gap-7">

      {/* BACK BUTTON */}
      <BackButton 
        style="w-fit text-(--muted) text-sm inline-flex items-center gap-2 font-bold cursor-pointer hover:text-(--orange)" 
        text="Go back"
      >
        <ChevronLeft size={16} />
      </BackButton>      

      <Suspense fallback={<p>LOADING.....</p>}>
        <PrivateContent params={params} />
      </Suspense>

    </div>
  )
}

async function PrivateContent({params} : {params: Promise<{id: string}>}){
  const { id } = await params;
  
  return (
    <MainContent postId={id} />
  )
}