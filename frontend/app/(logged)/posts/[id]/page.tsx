import { getTokenData } from "@/lib/token";
import MainContent from "./mainContent";
import { Suspense } from "react";
import UserInfoProvider from "@/components/providers/UserProvider";
import { redirect } from "next/navigation";

export default async function PostPage({params} : {params: Promise<{id: string}>}){   
  return (
    <div className="xl:h-full min-h-full w-full flex flex-col lg:p-2 justify-start">
      <Suspense fallback={<p>LOADING.....</p>}>
        <PrivateContent params={params} />
      </Suspense>
    </div>
  )
}

async function PrivateContent({params} : {params: Promise<{id: string}>}){
  const { sub } = await getTokenData({cookie_name: "stackup_token"});
  const { id } = await params;

  if(!sub) redirect("/auth");

  return (
    <UserInfoProvider userId={parseInt(sub)}>
      <MainContent postId={id} />
    </UserInfoProvider>
  )
}

