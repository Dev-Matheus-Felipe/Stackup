import ThemeButton from "@/components/buttons/ThemeButton";
import { getTokenData } from "@/lib/token";
import { LibraryBig } from "lucide-react";
import { Suspense } from "react";
import CodeVerificationContent from "./privateContent";
import { redirect } from "next/dist/server/api-utils";

export default function AuthCodeVerification(){

  return (
    <div className="flex h-screen w-full flex-col">

      <header className="bg-(--surface) w-full py-5 flex items-center justify-between max-sm:hidden px-[2%] z-100">

        {/* LEFT SIDE */}
        <div className="flex gap-2 items-center justify-start">

          <div className=" p-2 rounded-md bg-(--orange)">
            <LibraryBig size={18} color="white" />
          </div>

          <h1 className="font-bold es:text-2xl text-lg max-es:hidden">
            Stack
            <span className="text-(--orange-dark)">up</span>
          </h1>
        </div>

        {/* THEME BUTTON -> RIGHT SIDE */}
        <ThemeButton style="w-11 h-11" />
      </header>

      <Suspense fallback={<p>LOADING</p>}>
        <PrivateContent />
      </Suspense>
    </div>
  );
}

async function PrivateContent(){
  const code_verification = await getTokenData({cookie_name: "stackup_code_verification"});

  if(!code_verification.codeExp){
    throw new Error("Somethong went wrong!");
  }

  return (
    <CodeVerificationContent exp={code_verification.codeExp}  />
  );
}