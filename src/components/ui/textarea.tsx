import * as React from "react"

import { cn } from "@/lib/utils"

function Textarea({ className, ...props }: React.ComponentProps<"textarea">) {
  return (
    <textarea
      data-slot="textarea"
      className={cn(
        "border-input placeholder:text-muted-foreground focus-visible:border-ring focus-visible:ring-ring/50 aria-invalid:ring-destructive/20 dark:aria-invalid:ring-destructive/40 aria-invalid:border-destructive dark:bg-input/30 flex field-sizing-content min-h-16 w-full rounded-xl border bg-white/75 px-3.5 py-2.5 text-base shadow-inner shadow-slate-900/[0.03] backdrop-blur transition-all duration-200 hover:border-emerald-300/80 outline-none focus-visible:ring-4 focus-visible:ring-ring/30 focus-visible:bg-white dark:focus-visible:bg-input/40 disabled:cursor-not-allowed disabled:opacity-50 md:text-sm",
        className
      )}
      {...props}
    />
  )
}

export { Textarea }
