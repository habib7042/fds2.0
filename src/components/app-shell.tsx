"use client"

import { useEffect, useState } from "react"
import Link from "next/link"
import { usePathname } from "next/navigation"
import { Download, FileText, Home, LayoutDashboard, MessagesSquare, ShieldCheck, X } from "lucide-react"

type BeforeInstallPromptEvent = Event & {
  prompt: () => Promise<void>
  userChoice: Promise<{ outcome: "accepted" | "dismissed" }>
}

/**
 * Futuristic app-shell touches (presentation only):
 * - floating glass bottom navigation on mobile, aware of the current route
 * - install prompt when the browser offers PWA installation
 * No data fetching, no caching of financial data.
 */
export function AppShell() {
  const pathname = usePathname() || "/"
  const [installEvent, setInstallEvent] = useState<BeforeInstallPromptEvent | null>(null)
  const [dismissed, setDismissed] = useState(false)

  useEffect(() => {
    const onPrompt = (e: Event) => {
      e.preventDefault()
      if (localStorage.getItem("fds-install-dismissed") !== "1") {
        setInstallEvent(e as BeforeInstallPromptEvent)
      }
    }
    window.addEventListener("beforeinstallprompt", onPrompt)
    return () => window.removeEventListener("beforeinstallprompt", onPrompt)
  }, [])

  const memberMatch = pathname.match(/^\/member\/([^/]+)/)
  const accountNumber = memberMatch?.[1]
  const isAdmin = pathname.startsWith("/admin")

  // Remember the signed-in panel so public pages (e.g. /policy) still offer
  // a way back to it. Previously the nav switched to the public হোম/নীতিমালা
  // set on /policy, stranding the user: হোম is the login page, which felt
  // like being logged out. This only reads the session keys — it never
  // clears them.
  const [session, setSession] = useState<{ admin: boolean; memberAccount: string | null }>({
    admin: false,
    memberAccount: null,
  })
  useEffect(() => {
    setSession({
      admin: !!localStorage.getItem("adminToken"),
      memberAccount: localStorage.getItem("memberAccount"),
    })
  }, [pathname])

  const panelAccount = accountNumber || (!isAdmin && !session.admin ? session.memberAccount : null)
  const items = panelAccount
    ? [
        { href: `/member/${panelAccount}`, label: "ড্যাশবোর্ড", icon: LayoutDashboard, active: pathname === `/member/${panelAccount}` },
        { href: `/member/${panelAccount}/community`, label: "কমিউনিটি", icon: MessagesSquare, active: pathname.includes("/community") },
        { href: "/policy", label: "নীতিমালা", icon: FileText, active: pathname === "/policy" },
        { href: "/", label: "হোম", icon: Home, active: pathname === "/" },
      ]
    : isAdmin || session.admin
      ? [
          { href: "/admin", label: "অ্যাডমিন", icon: ShieldCheck, active: isAdmin },
          { href: "/policy", label: "নীতিমালা", icon: FileText, active: pathname === "/policy" },
          { href: "/", label: "হোম", icon: Home, active: pathname === "/" },
        ]
      : [
          { href: "/", label: "হোম", icon: Home, active: pathname === "/" },
          { href: "/policy", label: "নীতিমালা", icon: FileText, active: pathname === "/policy" },
        ]

  const install = async () => {
    if (!installEvent) return
    await installEvent.prompt()
    const choice = await installEvent.userChoice
    if (choice.outcome === "dismissed") localStorage.setItem("fds-install-dismissed", "1")
    setInstallEvent(null)
  }

  const dismiss = () => {
    localStorage.setItem("fds-install-dismissed", "1")
    setDismissed(true)
    setInstallEvent(null)
  }

  return (
    <>
      {installEvent && !dismissed && (
        <div className="fixed inset-x-4 bottom-24 z-50 md:inset-x-auto md:right-6 md:bottom-24 md:w-80">
          <div className="glass-strong flex items-center gap-3 rounded-3xl p-3.5">
            <div className="gloss-primary flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl text-white shadow-lg shadow-emerald-600/30">
              <Download className="h-5 w-5" />
            </div>
            <div className="min-w-0 flex-1">
              <p className="text-sm font-bold leading-tight">FDS অ্যাপ ইনস্টল করুন</p>
              <p className="text-xs text-muted-foreground">হোম স্ক্রিন থেকে সরাসরি খুলুন</p>
            </div>
            <button
              onClick={install}
              className="gloss-primary shrink-0 rounded-xl px-3.5 py-2 text-sm font-semibold text-white shadow-md shadow-emerald-600/25 transition hover:brightness-110 active:scale-95"
            >
              ইনস্টল
            </button>
            <button onClick={dismiss} aria-label="বন্ধ করুন" className="shrink-0 rounded-full p-1 text-muted-foreground transition hover:bg-muted">
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>
      )}

      <nav
        aria-label="অ্যাপ নেভিগেশন"
        className="fixed inset-x-0 bottom-0 z-40 px-4 pb-[max(env(safe-area-inset-bottom),0.75rem)] md:hidden"
      >
        <div className="glass-strong mx-auto flex max-w-md items-stretch justify-around rounded-[1.75rem] p-1.5 shadow-2xl shadow-emerald-900/20">
          {items.map(({ href, label, icon: Icon, active }) => (
            <Link
              key={href + label}
              href={href}
              aria-current={active ? "page" : undefined}
              className={`flex flex-1 flex-col items-center gap-0.5 rounded-3xl px-2 py-2 text-[11px] font-semibold transition-all duration-300 active:scale-95 ${
                active
                  ? "gloss-primary text-white shadow-lg shadow-emerald-600/30"
                  : "text-muted-foreground hover:text-emerald-700 dark:hover:text-emerald-300"
              }`}
            >
              <Icon className="h-5 w-5" />
              {label}
            </Link>
          ))}
        </div>
      </nav>
    </>
  )
}
