"use client"

import { LoginSchema, LoginSchemaType, RegisterSchema, RegisterSchemaType } from "@/lib/zod/authSchemas";
import { zodResolver } from "@hookform/resolvers/zod";
import { authAction } from "@/lib/actions/auth";
import { useForm } from "react-hook-form";
import { useState } from "react"
import { Eye, EyeOff, LibraryBig, LoaderIcon } from "lucide-react";
import { useRouter } from "next/navigation";
import { toast } from "sonner";
import { cn } from "cn";
import Link from "next/link";
import Image from "next/image";

// MANAGE AUTH METHODS DYNAMICLY INSTEAD OF CREATING ONE FOR EACH OF THEM

type FormStateType = {
  type: "login" | "register",
  schema: typeof LoginSchema | typeof RegisterSchema,

  uptitle: string,
  title: string,
  sub: string,
  text: string,
  span: string
};

const authMethods: Record<FormStateType["type"], FormStateType> = {
  register: {
    type: "register",
    schema: RegisterSchema,

    uptitle: "CREATE A NEW ACCOUNT",
    title: "Log in to your account",
    sub: "Continue where you stopped and look at it's new.",

    text: "Already have an account?",
    span: "Log in"
  },
  
  login: {
    type: "login",
    schema: LoginSchema,

    uptitle: "WELCOME BACK",
    title: "Start your jorney",
    sub: "Join to the community in a few seconds.",
    text: "Doesn't have an account yet?",
    span: "Sin up"
  },
};

export default function AuthContent(){
  const router = useRouter();

  // (LOGIN OR REGISTER) STATES
  const [formState, setFormState] = useState<FormStateType["type"]>("login");
  const [passwordEnable, setPasswordEnalbe] = useState<boolean>(false);

  const selectedAuth = authMethods[formState];
  const EyeIcon = passwordEnable ? Eye : EyeOff

  const {
    register,
    handleSubmit,
    setError,
    formState: {errors, isSubmitting},
  
  } = useForm<LoginSchemaType | RegisterSchemaType>({
    resolver: zodResolver(selectedAuth.schema)
  });

  const handleAuth = async (data: LoginSchemaType | RegisterSchemaType) => {
    const loading = toast.loading("Logging in...");

    const res = await authAction({data, type: selectedAuth.type});
    console.log(res);

    if(res.ok && res.tokenType){
      toast.success(res.message, {id: loading});
      
      router.replace(res.tokenType == "ACCESS" ? "/" : "/auth/code-verification");
      return;
    }

    if(res.erros){
      const errosList = Object.entries(res.erros) as ["password" | "name" | "email", string][];

      for (const [name, message] of errosList) {
        setError(name, { type: "validate", message });
      }

    } else {
      setError("email", {type: "validate", message: "Wrong email or password!"});
      setError("password", {type: "validate", message: "Wrong email or password!"});
    }

    toast.error(res.message, {id: loading});
  };


  return (
    <div className="flex flex-1 flex-col items-end justify-start gap-5 es:p-5 p-4">
      <div className="flex w-full flex-1 flex-col es:gap-10 gap-2 items-center es:justify-center">
        {/* HEADER */}
        <div className="lg:hidden flex gap-2 items-center justify-start max-md:justify-center mb-5 md:w-110 w-full">
          <div className="p-2 rounded-md bg-(--orange)"><LibraryBig size={25} /></div>
          <h1 className="font-bold text-lg">
            Stack
            <span className="text-(--orange-dark)">up</span>
          </h1>
        </div>

        {/* FORM */}
        <div className="flex flex-col gap-5 max-md:w-full">

          {/* TITLE */}
          <div className=" flex flex-col gap-2 max-md:items-center">
            <h3 className="font-semibold text-(--orange-dark) text-xs tracking-widest">{selectedAuth.uptitle}</h3>
            <h1 className="font-extrabold text-3xl">{selectedAuth.title}</h1>
            <p className="text-(--muted) text-xs">{selectedAuth.sub}</p>
          </div>

          <form className="flex flex-col gap-5" onSubmit={handleSubmit(handleAuth)}>
            { formState == "register" &&
              <div className="flex flex-col gap-2 text-xs">
                <label htmlFor="username" className="font-bold">Name</label>

                <input 
                  {...register("name")} 
                  id="name"
                  type="text"
                  placeholder="How do we can call you?"
                  className={`bg-transparent md:w-110 w-full max-md:w-full p-4  border border-(--border) rounded-md 
                  outline-none focus:ring-1 focus:ring-(--orange-dark) `}
                 />
              
              </div>
            }

            <div className="flex flex-col gap-2 text-xs">
              <label htmlFor="email" className="text-xs font-bold">E-mail</label>
              <input 
                {...register("email")} 
                id="email"
                type="email"
                placeholder="you@example.com"
                className={`bg-transparent md:w-110 w-full max-md:w-full p-4  border border-(--border) rounded-md 
                outline-none focus:ring-1 focus:ring-(--orange-dark)`}
              />

              { errors.email && <p className="text-red-500 mb-2">{errors.email.message}</p> }
            </div>

            <div className="flex flex-col gap-2 text-xs">
              <label htmlFor="password" className="font-bold">Password</label>
              <div className="md:w-110 w-full max-md:w-full relative">
                <input 
                  {...register("password")} 
                  id="password"
                  type={passwordEnable ? "text" : "password"}
                  placeholder="Minimumn of 8 characters"
                  className={`bg-transparent md:w-110 w-full max-md:w-full p-4  border border-(--border) rounded-md 
                  outline-none focus:ring-1 focus:ring-(--orange-dark) `}
                />

                <button 
                  type="button" 
                  onClick={() => setPasswordEnalbe(prev => !prev)}
                  className="absolute top-1/2 right-3 -translate-y-1/2 p-1.5 rounded hover:bg-(--button-hover) cursor-pointer"
                >
                  <EyeIcon size={16} color="var(--muted)" />
                </button>
              </div>

                { errors.password && <p className="text-red-500 mb-2">{errors.password.message}</p> }
            </div>

            <button 
              disabled={isSubmitting}
              type="submit" 
              className={`cursor-pointer hover:bg-(--orange-dark) text-center w-full es:py-4 py-3 bg-(--orange) text-white text-sm 
              rounded-md font-bold flex items-center gap-2 justify-center`}
            >
              { isSubmitting && <LoaderIcon role="status" aria-label="Loading" className={cn("size-4 animate-spin")}/> }

              {formState == "login" ? "Login in the community" : "Create my account"}
              
              {isSubmitting && "..."}

            </button>


            <div className="flex w-full gap-3 items-center text-xs text-(--muted)">
              <div className="border-b border-(--border) flex-1  rounded"/>
              <span>or continue with</span>
              <div className="border-b border-(--border) flex-1  rounded"/>
            </div>
          </form>


          <div className="flex gap-3 text-sm">
            <button 
              type="button"
              className={`hover:border-(--orange) hover:text-(--orange) cursor-pointer w-1/2 py-3 font-semibold border border-(--border)
                flex gap-3 items-center justify-center`}
                onClick={() => window.location.assign("http://localhost/oauth2/authorization/google")}     
                >
              <Image src={"/google.png"} alt={"google"} width={20} height={20} />
              Google
            </button> 
            
            <button 
              type="button"
              className={`hover:border-(--orange) hover:text-(--orange) cursor-pointer w-1/2 py-3 font-semibold border border-(--border)
              flex gap-3 items-center justify-center`}
            >
                <Image src={"/githubIcon.png"} alt={"github"} width={20} height={20} />
                Github
            </button> 
          </div>
        </div>

        {/* MESSAGE */}
        <p className="text-(--muted) text-xs w-full flex gap-2 justify-center-safe mt-4">
          {selectedAuth.text} 
          <span 
            onClick={() => setFormState(prev => prev == "login" ? "register" : "login")}
            className="text-(--orange-dark) font-bold cursor-pointer hover:underline"
          > 
            {selectedAuth.span}
            </span>
        </p>
      </div>

      <p className="text-xs text-(--muted)">© 2026 Stackup. Built by builders, for builders.</p>
    </div>
  )
}