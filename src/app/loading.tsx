export default function Loading() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-5 px-6 text-center">
      <div className="gloss-hero flex h-20 w-20 animate-pulse items-center justify-center rounded-[1.75rem] text-2xl font-extrabold text-white shadow-2xl shadow-emerald-900/30 ring-1 ring-white/40 ring-inset">
        FDS
      </div>
      <div>
        <p className="text-gradient text-lg font-extrabold">Friends Development Society</p>
        <p className="mt-1 text-sm text-muted-foreground">লোড হচ্ছে…</p>
      </div>
      <div className="h-1.5 w-44 overflow-hidden rounded-full bg-emerald-900/10 dark:bg-white/10">
        <div className="app-loading-bar h-full w-1/2 rounded-full bg-gradient-to-r from-emerald-500 via-teal-400 to-amber-400" />
      </div>
    </div>
  )
}
