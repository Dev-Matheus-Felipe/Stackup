import { Skeleton } from "@/components/ui/skeleton";
import { Tag } from "lucide-react";

export default function ProfileLoading(){
  return (
    <div className="w-full h-full lg:p-2 flex flex-col items-center gap-5">

      {/* BANNER */}
      <Skeleton 
        className="w-full bg-(--loading-color) rounded-2xl h-55 border border-(--border)" 
      />

      <div className="grid lg:grid-cols-[3.5fr_1fr] grid-cols-1 w-full gap-5 overflow-hidden">

        {/* CARDS */}
        <div className="flex flex-col flex-1 gap-5 overflow-auto">
          <div className="col-span-1 col-start-1 grid s:grid-cols-4 grid-cols-2 gap-5 flex-wrap">
            { [0,1,2,3].map(el => (
              <Skeleton
                className="bg-(--loading-color) col-span-1 s:h-25 h-20 px-6 rounded border border-(--border)"
                key={el}
              />
            )) }
          </div>

          <Skeleton className="col-span-1 col-start-1  gap-5 bg-(--surface) rounded p-5 border border-(--border) overflow-auto">
            <div className="flex flex-col gap-1 pb-2">
              <h1 className="text-lg font-semibold">Recent Ativities</h1>
              <p className="text-sm text-(--muted)">Look at some of your last contributions.</p>
            </div>
          </Skeleton>
        </div>
        
        {/* ACHIEVEMENTS AND TAGS */}
        <div className="flex flex-col flex-1 gap-5 col-span-1">
          <Skeleton className="col-span-1 lg:col-start-2 rounded-md row-start-auto w-full bg-(--loading-color) h-60 border border-(--border) p-5" />

          <Skeleton className="col-span-1 lg:col-start-2 rounded-md row-start-auto w-full bg-(--surface) max-h-55 border border-(--border) p-5">
            <div className="flex w-full gap-3 items-center">
              <Tag size={16} color="var(--muted)" />
              <h1 className="text-md font-bold">Your most used tags</h1>
            </div>
          </Skeleton>

        </div>
      </div>

    </div>
  );
}