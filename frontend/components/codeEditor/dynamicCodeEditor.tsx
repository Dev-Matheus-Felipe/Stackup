"use client";

import dynamic from "next/dynamic";

const DynamicCodeEditor = dynamic(
  () => import("./codeEditor"),
  {
    ssr: false,
    loading: () => (
      <div className="h-62.5 rounded border border-(--border) text-sm p-4 bg-(--codeEditor-bg)">
        Loading editor...
      </div>
    ),
  }
);

export default DynamicCodeEditor;