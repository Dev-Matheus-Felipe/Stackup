"use client";

import CodeMirror from "@uiw/react-codemirror";
import { javascript } from "@codemirror/lang-javascript";
import { githubDark, githubLight } from "@uiw/codemirror-theme-github";
import { useTheme } from "next-themes";
import { useEffect, useState } from "react";

interface Props {
  value: string;
  readonly: boolean;
  onChange: (value: string) => void;
}

export default function CodeEditor({ value, onChange, readonly }: Props) {
  const [mounted, setMounted] = useState(false);
  const {theme} = useTheme();

  useEffect(() => setMounted(true), []);

  if (!mounted){
    return (
      <div className="h-62.5 rounded border border-(--border) text-sm p-4 bg-[#0d1117]">
        Loading editor...
      </div>
    )
  }

  return (
    <CodeMirror
      value={value}
      height={(readonly && value.length >= 1) ? "auto" : "250px"}
      theme={theme == "dark" ? githubDark : githubLight}
      extensions={[javascript()]}
      readOnly={readonly}
      onChange={readonly ? undefined : onChange}
      placeholder={"Your code goes here..."}
      basicSetup={{
        lineNumbers: true,
        foldGutter: true,
        autocompletion: true,
        bracketMatching: true,
      }}
    />
  );
}