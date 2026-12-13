"use client"

import ThemeButton from "@/components/buttons/ThemeButton";
import { Check, LibraryBig } from "lucide-react";

import {
  InputOTP,
  InputOTPGroup,
  InputOTPSlot,
} from "@/components/ui/input-otp"

import { useForm } from "react-hook-form";
import { CodeVerificationSchema, CodeVerificationSchemaType } from "@/lib/zod/codeVerificationSchema";
import { zodResolver } from "@hookform/resolvers/zod";
import { toast } from "sonner";
import { useRouter } from "next/navigation";
import CodeVerificationAction from "@/lib/actions/codeVerification";

export default function AuthCodeVerification(){
  const router = useRouter();

  const {
    handleSubmit,
    setValue,
    formState: {errors}
  } = useForm<CodeVerificationSchemaType>({
    resolver: zodResolver(CodeVerificationSchema),

    defaultValues: {
      code: ""
    }
  }); 

  async function handleCodeSubmit(data: CodeVerificationSchemaType){
    const loading = toast.loading("Verifing...");

    const res = await CodeVerificationAction({data});
  
    if(res.ok){
      toast.success(res.message, {id: loading});
      
      if(res.tokenType == "ACCESS") router.replace("/");

      return;
    }

    toast.error(res.message, {id: loading});
  }
  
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

      <main className="flex-1 relative flex items-center justify-center overflow-hidden p-5">
        <div 
          className={`w-90 h-90 opacity-[0.1] bg-(--orange-dark) rounded-full blur-2xl shadow-[0px_0px_50px_var(--orange)]
          absolute left-0 -translate-x-1/2 top-20`} 
        />

        <div 
          className={`w-90 h-90 opacity-[0.1] bg-blue-900 rounded-full blur-2xl shadow-[0px_0px_50px_var(--orange)]
          absolute right-0 translate-x-1/2 bottom-10`} 
        />

        {/* MODAL */}
        <form
          onSubmit={handleSubmit(handleCodeSubmit)} 
          className="flex flex-col max-w-130 sm:gap-6 gap-5 w-full bg-(--surface) py-6 px-4 justify-start items-center rounded-2xl border border-(--border)"
        >
            <div className="p-4 rounded-2xl shadow-[0_0_7px_var(--orange)] bg-(--orange)/20 border border-(--orange) ">
              <Check size={25} color="var(--orange)"  />
            </div>

            <p className="text-(--orange-dark) uppercase font-semibold text-xs tracking-widest">Security Verification</p>

            <div className="flex flex-col gap-2 text-center w-[90%]">
              <h1 className="font-bold text-3xl max-es:text-2xl">Check your mail</h1>
              <p className="text-sm text-(--muted)">
                We have sent you a 8 digit code to <span className="text-(--color)">email-example.gmail.com</span>. Type it below to
                confirm you acess.
              </p>
            </div>

            <div className="flex flex-col gap-3">
              <InputOTP 
                maxLength={8} 
                containerClassName="w-full"

                onChange={(value) => {
                  setValue("code", value, {
                    shouldDirty: true,
                    shouldValidate: true
                  })
                }}
              >

                <InputOTPGroup className="flex w-full justify-between gap-1 max-sm:flex-wrap">
                  {Array.from({ length: 8 }).map((_, index) => (
                    <InputOTPSlot
                      key={index}
                      index={index}
                      className="h-14 flex-1 min-w-14 rounded-lg! border! border-(--border) bg-(--background) text-xl font-semibold"
                    />
                  ))}
                </InputOTPGroup>
              </InputOTP>

              <div className="flex items-center w-full justify-between">
                <div className="flex items-center gap-1">
                  <p className="text-xs text-(--muted)">Code expires in </p>
                  <p className="text-(--color) text-xs">02:59</p>
                </div>

                <p className="text-sm text-(--orange-dark) font-bold">resend code</p>
              </div>
            </div>
                        

            <button 
              className="w-full mt-5 bg-(--orange) text-white rounded-lg es:py-4 py-3 text-sm font-semibold cursor-pointer hover:bg-(--orange-dark)"
            >
              Verify Code
            </button>

            <div className="w-full border border-(--border)" />
            <p className="w-full text-center text-xs text-(--muted)">Don't share this code with anyone</p>
        </form>

      </main>


    </div>
  );
}