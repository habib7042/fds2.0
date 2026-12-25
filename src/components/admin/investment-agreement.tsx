"use client"

import { useMemo, useState } from "react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { Badge } from "@/components/ui/badge"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select"
import { Printer, Save, ScrollText, History, RotateCcw, Sparkles } from "lucide-react"
import { toast } from "sonner"

// ---------------------------------------------------------------------------
// বিনিয়োগ চুক্তিপত্র (investment agreement) — admin-only.
// Draft + live preview + print on Bangladesh government stamp paper +
// submit-to-record. Records live in the existing Investment table behind the
// AGREEMENT_V1: marker in `description`, status "AGREEMENT" until the admin
// activates the investment (then it deducts from the fund like any other
// ACTIVE investment). No schema change.
// ---------------------------------------------------------------------------

export interface AgreementInvestment {
  id: string
  amount: number
  project: string
  status: string
  date: string
  description?: string | null
  createdAt: string
}

interface AgreementForm {
  agreementDate: string
  representativeName: string
  representativeDesignation: string
  secondPartyName: string
  fatherName: string
  address: string
  nid: string
  mobile: string
  amount: string
  handoverDate: string
  handoverMethod: string
  termStart: string
  termEnd: string
  monthlyProfit: string
  returnDeadline: string
  lossLiability: string
  extraComment: string
  witness1Name: string
  witness1Mobile: string
  witness2Name: string
  witness2Mobile: string
  aiClauses: string
}

const MARKER = "AGREEMENT_V1:"

const toBn = (value: number | string): string =>
  value
    .toString()
    .replace(/\d/g, (d) => "০১২৩৪৫৬৭৮৯"[parseInt(d, 10)])

// Indian/Bangladeshi grouping: 100000 -> ১,০০,০০০
const formatBnAmount = (amount: number): string => {
  if (!Number.isFinite(amount)) return "০"
  const [whole, fraction] = amount.toFixed(2).split(".")
  const grouped = Number(whole).toLocaleString("en-IN")
  const trimmed =
    fraction === "00" ? grouped : `${grouped}.${fraction.replace(/0+$/, "")}`
  return toBn(trimmed)
}

const BN_ONES = [
  "শূন্য", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
  "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোলো", "সতেরো", "আঠারো", "ঊনিশ", "বিশ",
  "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আঠাশ", "ঊনত্রিশ", "ত্রিশ",
  "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ", "চল্লিশ",
  "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ", "পঞ্চাশ",
  "একান্ন", "বাহান্ন", "তিপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট", "ষাট",
  "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি", "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর", "সত্তর",
  "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর", "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি", "আশি",
  "একাশি", "বিরাশি", "তিরাশি", "চুরাশি", "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই", "নব্বই",
  "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই", "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই",
]

// Amount in Bangla words, lakh/crore system. 100000 -> "এক লক্ষ"
export const amountInBanglaWords = (amount: number): string => {
  if (!Number.isFinite(amount) || amount <= 0) return "শূন্য"
  let n = Math.floor(amount)
  const parts: string[] = []

  const crore = Math.floor(n / 10000000)
  if (crore > 0) {
    parts.push(`${amountInBanglaWords(crore)} কোটি`)
    n %= 10000000
  }
  const lakh = Math.floor(n / 100000)
  if (lakh > 0) {
    parts.push(`${BN_ONES[lakh]} লক্ষ`)
    n %= 100000
  }
  const thousand = Math.floor(n / 1000)
  if (thousand > 0) {
    parts.push(`${BN_ONES[thousand]} হাজার`)
    n %= 1000
  }
  const hundred = Math.floor(n / 100)
  if (hundred > 0) {
    parts.push(`${BN_ONES[hundred]} শত`)
    n %= 100
  }
  if (n > 0) parts.push(BN_ONES[n])
  return parts.join(" ")
}

const BN_MONTHS = [
  "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
  "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর",
]

const formatBnDate = (iso: string): string => {
  if (!iso) return "................"
  const [y, m, d] = iso.split("-").map(Number)
  if (!y || !m || !d) return "................"
  return `${toBn(d)} ${BN_MONTHS[m - 1]} ${toBn(y)}`
}

const todayIso = () => {
  const now = new Date()
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
  return local.toISOString().slice(0, 10)
}

const addOneYearMinusDay = (iso: string): string => {
  if (!iso) return ""
  const [y, m, d] = iso.split("-").map(Number)
  const end = new Date(y + 1, m - 1, d - 1)
  const local = new Date(end.getTime() - end.getTimezoneOffset() * 60000)
  return local.toISOString().slice(0, 10)
}

const defaultForm = (): AgreementForm => {
  const today = todayIso()
  const termEnd = addOneYearMinusDay(today)
  return {
    agreementDate: today,
    representativeName: "আহসান হাবিব",
    representativeDesignation: "অ্যাকাউন্টেন্ট",
    secondPartyName: "আতিক উল্লাহ",
    fatherName: "",
    address: "",
    nid: "",
    mobile: "",
    amount: "100000",
    handoverDate: today,
    handoverMethod: "নগদ",
    termStart: today,
    termEnd,
    monthlyProfit: "400",
    returnDeadline: termEnd,
    lossLiability: "",
    extraComment: "",
    witness1Name: "",
    witness1Mobile: "",
    witness2Name: "",
    witness2Mobile: "",
    aiClauses: "",
  }
}

const blank = (value: string, dots = "................") =>
  value.trim() ? value.trim() : dots

const escapeHtml = (value: string) =>
  value
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")

function agreementClauses(form: AgreementForm): string[] {
  const amount = Number(form.amount) || 0
  const profit = Number(form.monthlyProfit) || 0
  return [
    `ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি দ্বিতীয় পক্ষকে বিনিয়োগ হিসেবে <b>${formatBnAmount(amount)}/- (${amountInBanglaWords(amount)}) টাকা</b> দিল। হস্তান্তরের তারিখ: <b>${formatBnDate(form.handoverDate)}</b>, মাধ্যম: <b>${escapeHtml(blank(form.handoverMethod))}</b>।`,
    `মেয়াদ <b>১ বছর</b> — <b>${formatBnDate(form.termStart)}</b> থেকে <b>${formatBnDate(form.termEnd)}</b> পর্যন্ত।`,
    `দ্বিতীয় পক্ষ প্রতি মাসে <b>${formatBnAmount(profit)}/- টাকা</b> লাভ দেবেন। প্রতিটি মাসের লাভ সেই মাসের মধ্যেই জমা দিয়ে প্রমাণ দিতে হবে।`,
    `মেয়াদ শেষে সম্পূর্ণ মূল টাকা <b>${formatBnAmount(amount)}/- টাকা</b> ফেরত দিতে হবে, শেষ তারিখ: <b>${formatBnDate(form.returnDeadline)}</b>।`,
    `দিতে বিলম্ব হলে আগেই জানাতে হবে; ক্ষতি হলে দায় কার হবে: <b>${escapeHtml(blank(form.lossLiability, "................................................................"))}</b>`,
    `মেয়াদের আগে চুক্তি শেষ করতে হলে দুই পক্ষের লিখিত সম্মতি লাগবে। মতভেদ হলে ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটির সভায় আলোচনা করে মীমাংসা হবে।`,
  ]
}

// AI-written clauses (editable) override the template when present.
function effectiveClauses(form: AgreementForm): string[] {
  const comment = form.extraComment.trim()
  const commentClause = comment
    ? [
        `অতিরিক্ত শর্ত/মন্তব্য: <b>${escapeHtml(comment).replace(/\n/g, "<br />")}</b>`,
      ]
    : []
  const ai = form.aiClauses.trim()
  if (!ai) return [...agreementClauses(form), ...commentClause]
  const clauses = ai
    .split(/\n+/)
    .map((line) => line.trim().replace(/^[০-৯0-9]+[.।)]\s*/, ""))
    .filter(Boolean)
    .map((line) =>
      escapeHtml(
        line
          .replace(/Friends Development Society\s*\(FDS\)/gi, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি")
          .replace(/Friends Development Society/gi, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি")
          .replace(/FDS\s*-?\s*এর/g, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটির")
          .replace(/\bFDS\b/g, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি")
      )
    )
  return [...clauses, ...commentClause]
}

function buildPrintHtml(form: AgreementForm, paper: "legal" | "a4"): string {
  const isLegal = paper === "legal"
  const clauses = effectiveClauses(form)
    .map((clause, i) => `<li>${clause}</li>`)
    .join("")

  return `<!DOCTYPE html>
<html lang="bn">
<head>
<meta charset="utf-8" />
<title>বিনিয়োগ চুক্তিপত্র</title>
<style>
  @page { size: ${isLegal ? "legal" : "A4"}; margin: ${isLegal ? "0.55in 0.75in" : "0.5in 0.65in"}; }
  * { box-sizing: border-box; }
  body {
    font-family: "Noto Sans Bengali", "Hind Siliguri", "SolaimanLipi", sans-serif;
    color: #111;
    font-size: ${isLegal ? "13pt" : "11.5pt"};
    line-height: 1.75;
    margin: 0;
  }
  /* Blank space left for the government stamp at the top of the paper */
  .stamp-space { height: ${isLegal ? "3.1in" : "2.3in"}; }
  h1 { text-align: center; font-size: ${isLegal ? "19pt" : "17pt"}; margin: 0 0 4pt; text-decoration: underline; }
  .date { text-align: right; margin-bottom: 10pt; }
  p { margin: 0 0 8pt; text-align: justify; }
  ol { margin: 0 0 14pt; padding-left: 1.6em; list-style-type: bengali; }
  ol li { margin-bottom: 7pt; text-align: justify; }
  .signatures { margin-top: ${isLegal ? "34pt" : "26pt"}; display: flex; justify-content: space-between; gap: 2em; }
  .signatures div { flex: 1; }
  .witnesses { margin-top: 30pt; display: flex; justify-content: space-between; gap: 2em; }
  .witnesses div { flex: 1; }
</style>
</head>
<body>
  <div class="stamp-space"></div>
  <h1>বিনিয়োগ চুক্তিপত্র</h1>
  <div class="date">তারিখ: <b>${formatBnDate(form.agreementDate)}</b></div>
  <p><b>প্রথম পক্ষ:</b> <b>ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি</b>, পক্ষে: নাম <b>${escapeHtml(blank(form.representativeName))}</b>, পদবি <b>${escapeHtml(blank(form.representativeDesignation))}</b></p>
  <p><b>দ্বিতীয় পক্ষ:</b> <b>${escapeHtml(blank(form.secondPartyName))}</b>, পিতা: <b>${escapeHtml(blank(form.fatherName))}</b>, ঠিকানা: <b>${escapeHtml(blank(form.address))}</b>, এনআইডি: <b>${escapeHtml(blank(form.nid))}</b>, মোবাইল: <b>${escapeHtml(blank(form.mobile))}</b></p>
  <ol>${clauses}</ol>
  <div class="signatures">
    <div>প্রথম পক্ষের স্বাক্ষর: ........................<br />তারিখ: ........................</div>
    <div>দ্বিতীয় পক্ষের স্বাক্ষর (<b>${escapeHtml(blank(form.secondPartyName))}</b>): ........................<br />তারিখ: ........................</div>
  </div>
  <div class="witnesses">
    <div>সাক্ষী ১: নাম <b>${escapeHtml(blank(form.witness1Name))}</b><br />স্বাক্ষর ........................ মোবাইল <b>${escapeHtml(blank(form.witness1Mobile))}</b></div>
    <div>সাক্ষী ২: নাম <b>${escapeHtml(blank(form.witness2Name))}</b><br />স্বাক্ষর ........................ মোবাইল <b>${escapeHtml(blank(form.witness2Mobile))}</b></div>
  </div>
</body>
</html>`
}

function parseAgreement(inv: AgreementInvestment): AgreementForm | null {
  if (!inv.description?.startsWith(MARKER)) return null
  try {
    const data = JSON.parse(inv.description.slice(MARKER.length))
    return {
      ...defaultForm(),
      ...data,
      amount: String(data.amount ?? inv.amount ?? ""),
      monthlyProfit: String(data.monthlyProfit ?? ""),
    }
  } catch {
    return null
  }
}

export default function InvestmentAgreement({
  investments,
  onRefresh,
}: {
  investments: AgreementInvestment[]
  onRefresh: () => void
}) {
  const [form, setForm] = useState<AgreementForm>(defaultForm)
  const [paper, setPaper] = useState<"legal" | "a4">("legal")
  const [saving, setSaving] = useState(false)
  const [aiLoading, setAiLoading] = useState(false)
  const [aiNotice, setAiNotice] = useState("")

  const savedRecords = useMemo(
    () =>
      investments
        .map((inv) => ({ inv, agreement: parseAgreement(inv) }))
        .filter(
          (entry): entry is { inv: AgreementInvestment; agreement: AgreementForm } =>
            entry.agreement !== null
        ),
    [investments]
  )

  const set = (field: keyof AgreementForm, value: string) =>
    setForm((prev) => ({ ...prev, [field]: value }))

  const handleTermStart = (value: string) => {
    const termEnd = addOneYearMinusDay(value)
    setForm((prev) => ({
      ...prev,
      termStart: value,
      termEnd,
      returnDeadline: termEnd,
    }))
  }

  const printAgreement = (agreement: AgreementForm) => {
    const printWindow = window.open("", "_blank")
    if (!printWindow) {
      toast.error("প্রিন্ট উইন্ডো খুলতে পারলাম না — ব্রাউজারে পপ-আপ অনুমতি দিন")
      return
    }
    printWindow.document.open()
    printWindow.document.write(buildPrintHtml(agreement, paper))
    printWindow.document.close()
    printWindow.focus()
    setTimeout(() => printWindow.print(), 350)
  }

  const handleAiDraft = async () => {
    setAiLoading(true)
    setAiNotice("")
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/investment-agreements/ai-draft", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          ...form,
          amount: Number(form.amount) || 0,
          monthlyProfit: Number(form.monthlyProfit) || 0,
          amountInWords: amountInBanglaWords(Number(form.amount) || 0),
          existingClauses: form.aiClauses,
        }),
      })
      const data = await response.json().catch(() => ({}))
      if (response.ok && data.text) {
        set("aiClauses", data.text)
        toast.success("AI দিয়ে শর্তাবলি তৈরি হয়েছে — দেখে সম্পাদনা করে নিন")
      } else {
        setAiNotice(
          data.error ||
            "AI দিয়ে লেখা তৈরি করা গেল না। টেমপ্লেটের খসড়াই ব্যবহার করুন।"
        )
      }
    } catch {
      setAiNotice("নেটওয়ার্ক সমস্যা — টেমপ্লেটের খসড়াই ব্যবহার করুন।")
    } finally {
      setAiLoading(false)
    }
  }

  const handleSubmit = async () => {
    if (!form.secondPartyName.trim()) {
      toast.error("দ্বিতীয় পক্ষের নাম দিন")
      return
    }
    if (!(Number(form.amount) > 0)) {
      toast.error("বিনিয়োগের পরিমাণ সঠিকভাবে দিন")
      return
    }
    const confirmed = window.confirm(
      "চুক্তিপত্রটি রেকর্ড হিসেবে সংরক্ষণ করা হবে। টাকা হস্তান্তর হয়ে গেলে সংরক্ষিত রেকর্ড থেকে “বিনিয়োগ চলমান করুন” চাপলে তবেই তহবিল থেকে টাকা বাদ যাবে। সংরক্ষণ করবেন?"
    )
    if (!confirmed) return

    setSaving(true)
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/investment-agreements", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          ...form,
          amount: Number(form.amount),
          monthlyProfit: Number(form.monthlyProfit) || 0,
        }),
      })
      if (response.ok) {
        toast.success("চুক্তিপত্রের রেকর্ড সংরক্ষণ হয়েছে")
        onRefresh()
      } else {
        const data = await response.json().catch(() => ({}))
        toast.error(data.error || "সংরক্ষণ করতে সমস্যা হয়েছে")
      }
    } catch {
      toast.error("নেটওয়ার্ক সমস্যা")
    } finally {
      setSaving(false)
    }
  }

  const updateStatus = async (inv: AgreementInvestment, status: string) => {
    const message =
      status === "ACTIVE"
        ? `“${inv.project}” চলমান বিনিয়োগ হিসেবে চালু করলে মোট তহবিল থেকে ৳${formatBnAmount(inv.amount)} বাদ যাবে। টাকা হস্তান্তর হয়ে গেছে তো?`
        : `মূল টাকা ফেরত এসেছে ধরে “${inv.project}” ফেরত হিসেবে চিহ্নিত করবেন?`
    if (!window.confirm(message)) return
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch(`/api/admin/investments/${inv.id}`, {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ status }),
      })
      if (response.ok) {
        toast.success("স্ট্যাটাস আপডেট হয়েছে")
        onRefresh()
      } else {
        toast.error("স্ট্যাটাস আপডেট করতে সমস্যা হয়েছে")
      }
    } catch {
      toast.error("নেটওয়ার্ক সমস্যা")
    }
  }

  const amount = Number(form.amount) || 0
  const statusBadge = (status: string) =>
    status === "ACTIVE" ? (
      <Badge className="bg-teal-500">চলমান বিনিয়োগ</Badge>
    ) : status === "RETURNED" ? (
      <Badge variant="secondary">ফেরত</Badge>
    ) : (
      <Badge variant="outline" className="border-amber-400 text-amber-700">
        চুক্তি সংরক্ষিত
      </Badge>
    )

  const field = (
    label: string,
    key: keyof AgreementForm,
    props: React.InputHTMLAttributes<HTMLInputElement> = {}
  ) => (
    <div className="space-y-1.5">
      <Label htmlFor={`agreement-${key}`}>{label}</Label>
      <Input
        id={`agreement-${key}`}
        value={form[key]}
        onChange={(e) => set(key, e.target.value)}
        {...props}
      />
    </div>
  )

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold flex items-center gap-2">
            <ScrollText className="h-5 w-5 text-teal-600" /> বিনিয়োগ চুক্তিপত্র
          </h2>
          <p className="text-sm text-muted-foreground">
            খসড়া তৈরি করে সরকারি স্ট্যাম্প পেপারে প্রিন্ট করুন, সাবমিট করে রেকর্ড রাখুন।
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <Select value={paper} onValueChange={(v) => setPaper(v as "legal" | "a4")}>
            <SelectTrigger className="w-[190px]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="legal">লিগ্যাল (স্ট্যাম্প পেপার)</SelectItem>
              <SelectItem value="a4">A4</SelectItem>
            </SelectContent>
          </Select>
          <Button variant="outline" onClick={() => printAgreement(form)}>
            <Printer className="mr-2 h-4 w-4" /> প্রিন্ট করুন
          </Button>
          <Button
            className="bg-gradient-to-r from-emerald-600 to-teal-700 text-white shadow-lg shadow-emerald-600/30 hover:brightness-110"
            onClick={handleSubmit}
            disabled={saving}
          >
            <Save className="mr-2 h-4 w-4" />
            {saving ? "সংরক্ষণ হচ্ছে..." : "সাবমিট করে রেকর্ড রাখুন"}
          </Button>
        </div>
      </div>

      <div className="grid gap-4 lg:grid-cols-2 items-start">
        {/* Form */}
        <Card>
          <CardHeader>
            <CardTitle className="text-base">চুক্তির তথ্য</CardTitle>
            <CardDescription>
              তথ্য বদলালেই ডান পাশের প্রিভিউ বদলে যাবে। ফাঁকা ঘর প্রিন্টে ডট লাইন হয়ে থাকবে।
            </CardDescription>
          </CardHeader>
          <CardContent className="space-y-5">
            <div className="grid gap-3 sm:grid-cols-2">
              {field("চুক্তির তারিখ", "agreementDate", { type: "date" })}
              {field("হস্তান্তরের মাধ্যম", "handoverMethod", {
                placeholder: "নগদ / ব্যাংক / বিকাশ",
              })}
            </div>

            <div>
              <p className="font-semibold text-sm mb-2 text-teal-700">প্রথম পক্ষ — ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি</p>
              <div className="grid gap-3 sm:grid-cols-2">
                {field("প্রতিনিধির নাম", "representativeName")}
                {field("পদবি", "representativeDesignation")}
              </div>
            </div>

            <div>
              <p className="font-semibold text-sm mb-2 text-teal-700">দ্বিতীয় পক্ষ</p>
              <div className="grid gap-3 sm:grid-cols-2">
                {field("নাম *", "secondPartyName")}
                {field("পিতার নাম", "fatherName")}
                {field("এনআইডি নম্বর", "nid")}
                {field("মোবাইল", "mobile")}
              </div>
              <div className="space-y-1.5 mt-3">
                <Label htmlFor="agreement-address">ঠিকানা</Label>
                <Textarea
                  id="agreement-address"
                  value={form.address}
                  onChange={(e) => set("address", e.target.value)}
                  rows={2}
                />
              </div>
            </div>

            <div>
              <p className="font-semibold text-sm mb-2 text-teal-700">বিনিয়োগ ও মেয়াদ</p>
              <div className="grid gap-3 sm:grid-cols-2">
                {field("বিনিয়োগের পরিমাণ (টাকা) *", "amount", {
                  type: "number",
                  min: "0",
                  step: "1",
                })}
                {field("মাসিক লাভ (টাকা)", "monthlyProfit", {
                  type: "number",
                  min: "0",
                  step: "1",
                })}
                {field("হস্তান্তরের তারিখ", "handoverDate", { type: "date" })}
                <div className="space-y-1.5">
                  <Label htmlFor="agreement-termStart">মেয়াদ শুরু</Label>
                  <Input
                    id="agreement-termStart"
                    type="date"
                    value={form.termStart}
                    onChange={(e) => handleTermStart(e.target.value)}
                  />
                </div>
                {field("মেয়াদ শেষ", "termEnd", { type: "date" })}
                {field("মূল টাকা ফেরতের শেষ তারিখ", "returnDeadline", {
                  type: "date",
                })}
              </div>
              {amount > 0 && (
                <p className="text-sm text-muted-foreground mt-2">
                  কথায়: <span className="font-semibold text-foreground">{amountInBanglaWords(amount)} টাকা</span>
                </p>
              )}
              <div className="space-y-1.5 mt-3">
                <Label htmlFor="agreement-lossLiability">
                  ক্ষতি হলে দায় কার হবে
                </Label>
                <Textarea
                  id="agreement-lossLiability"
                  value={form.lossLiability}
                  onChange={(e) => set("lossLiability", e.target.value)}
                  rows={2}
                  placeholder="যেমন: ক্ষতি হলে দ্বিতীয় পক্ষ মূল টাকার দায় নেবেন"
                />
              </div>
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="agreement-extraComment">
                অতিরিক্ত মন্তব্য / শর্ত (ঐচ্ছিক)
              </Label>
              <Textarea
                id="agreement-extraComment"
                value={form.extraComment}
                onChange={(e) => set("extraComment", e.target.value)}
                rows={2}
                placeholder="যেমন: সর্বনিম্ন ৪০০ টাকা, এর বেশি হতে পারে — খালি রাখলে চুক্তিতে কিছু ছাপা হবে না"
              />
              <p className="text-xs text-muted-foreground">
                এখানে লিখলে তা চুক্তিপত্রে অতিরিক্ত শর্ত হিসেবে ছাপা হবে এবং
                রেকর্ডেও জমা থাকবে।
              </p>
            </div>

            <div>
              <p className="font-semibold text-sm mb-2 text-teal-700">সাক্ষী</p>
              <div className="grid gap-3 sm:grid-cols-2">
                {field("সাক্ষী ১ — নাম", "witness1Name")}
                {field("সাক্ষী ১ — মোবাইল", "witness1Mobile")}
                {field("সাক্ষী ২ — নাম", "witness2Name")}
                {field("সাক্ষী ২ — মোবাইল", "witness2Mobile")}
              </div>
            </div>

            <div className="rounded-xl border border-amber-200 bg-amber-50/60 dark:bg-amber-950/20 p-4 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="font-semibold text-sm text-amber-800 dark:text-amber-200">
                  AI দিয়ে শর্তাবলি লেখা
                </p>
                <Button
                  type="button"
                  size="sm"
                  variant="outline"
                  onClick={handleAiDraft}
                  disabled={aiLoading}
                >
                  <Sparkles className="mr-2 h-4 w-4" />
                  {aiLoading ? "AI লিখছে..." : "AI দিয়ে শর্ত তৈরি করুন"}
                </Button>
              </div>
              <p className="text-xs text-muted-foreground">
                উপরের তথ্য থেকে AI বাংলায় শর্তাবলি খসড়া করে দেবে। লেখাটা এখানেই
                সম্পাদনা করা যাবে; প্রিন্ট ও রেকর্ডে এই লেখাটাই যাবে। AI নিজে থেকে
                কিছু সংরক্ষণ করবে না।
              </p>
              {aiNotice && (
                <p className="text-sm text-amber-800 dark:text-amber-200 bg-amber-100/70 dark:bg-amber-900/30 rounded-lg px-3 py-2">
                  {aiNotice}
                </p>
              )}
              <Textarea
                value={form.aiClauses}
                onChange={(e) => set("aiClauses", e.target.value)}
                rows={8}
                placeholder="AI দিয়ে তৈরি শর্তাবলি এখানে আসবে। খালি থাকলে টেমপ্লেটের শর্তই প্রিন্ট হবে।"
              />
              {form.aiClauses.trim() && (
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  onClick={() => set("aiClauses", "")}
                >
                  <RotateCcw className="mr-2 h-4 w-4" /> টেমপ্লেটের শর্তে ফিরুন
                </Button>
              )}
            </div>

            <Button
              variant="ghost"
              size="sm"
              onClick={() => setForm(defaultForm())}
            >
              <RotateCcw className="mr-2 h-4 w-4" /> নতুন খসড়া (ডিফল্ট মান)
            </Button>
          </CardContent>
        </Card>

        {/* Live preview */}
        <div className="lg:sticky lg:top-4">
          <div className="rounded-2xl bg-white text-slate-900 shadow-xl ring-1 ring-slate-200 p-5 sm:p-7 text-[15px] leading-8">
            <div className="flex h-36 sm:h-44 items-center justify-center rounded-lg border-2 border-dashed border-amber-300 bg-amber-50/60 text-center text-sm text-amber-700 px-4">
              সরকারি স্ট্যাম্পের জন্য এই জায়গাটা ফাঁকা থাকবে
              <br />
              (প্রিন্টে এই বাক্স ও লেখা ছাপা হবে না)
            </div>
            <h3 className="mt-5 text-center text-xl font-bold underline underline-offset-4">
              বিনিয়োগ চুক্তিপত্র
            </h3>
            <p className="text-right">তারিখ: <b>{formatBnDate(form.agreementDate)}</b></p>
            <p>
              <b>প্রথম পক্ষ:</b> <b>ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি</b>, পক্ষে: নাম{" "}
              <b>{blank(form.representativeName)}</b>, পদবি{" "}
              <b>{blank(form.representativeDesignation)}</b>
            </p>
            <p>
              <b>দ্বিতীয় পক্ষ:</b> <b>{blank(form.secondPartyName)}</b>, পিতা:{" "}
              <b>{blank(form.fatherName)}</b>, ঠিকানা: <b>{blank(form.address)}</b>,
              এনআইডি: <b>{blank(form.nid)}</b>, মোবাইল: <b>{blank(form.mobile)}</b>
            </p>
            <ol className="pl-6 space-y-2 mt-2" style={{ listStyleType: "bengali" }}>
              {effectiveClauses(form).map((clause, i) => (
                <li
                  key={i}
                  dangerouslySetInnerHTML={{ __html: clause }}
                />
              ))}
            </ol>
            <div className="mt-10 grid grid-cols-2 gap-6">
              <div>
                প্রথম পক্ষের স্বাক্ষর: ........................
                <br />
                তারিখ: ........................
              </div>
              <div>
                দ্বিতীয় পক্ষের স্বাক্ষর (<b>{blank(form.secondPartyName)}</b>):
                ........................
                <br />
                তারিখ: ........................
              </div>
            </div>
            <div className="mt-8 grid grid-cols-2 gap-6">
              <div>
                সাক্ষী ১: নাম <b>{blank(form.witness1Name)}</b>
                <br />
                স্বাক্ষর ........................ মোবাইল{" "}
                <b>{blank(form.witness1Mobile)}</b>
              </div>
              <div>
                সাক্ষী ২: নাম <b>{blank(form.witness2Name)}</b>
                <br />
                স্বাক্ষর ........................ মোবাইল{" "}
                <b>{blank(form.witness2Mobile)}</b>
              </div>
            </div>
          </div>
          <p className="text-xs text-muted-foreground mt-2">
            প্রিন্টের সময় কাগজের সাইজ অনুযায়ী উপরের ফাঁকা জায়গা ঠিক হবে — লিগ্যাল
            স্ট্যাম্প পেপারে স্ট্যাম্পের নিচ থেকে লেখা শুরু হবে।
          </p>
        </div>
      </div>

      {/* Saved records */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <History className="h-4 w-4 text-teal-600" /> সংরক্ষিত চুক্তিপত্রের রেকর্ড
          </CardTitle>
          <CardDescription>
            সাবমিট করা চুক্তি এখানে থাকবে। টাকা হস্তান্তর হলে “বিনিয়োগ চলমান করুন”
            চাপুন — তখনই তহবিল থেকে টাকা বাদ যাবে, আলাদা করে আর বিনিয়োগ যোগ
            করবেন না।
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-3">
          {savedRecords.length === 0 ? (
            <p className="text-sm text-muted-foreground py-4 text-center">
              এখনো কোনো চুক্তিপত্র সংরক্ষণ করা হয়নি
            </p>
          ) : (
            savedRecords.map(({ inv, agreement }) => (
              <div
                key={inv.id}
                className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-border/60 bg-white/50 dark:bg-slate-800/40 px-4 py-3"
              >
                <div>
                  <p className="font-semibold">
                    {agreement.secondPartyName}{" "}
                    <span className="text-teal-700">
                      ৳{formatBnAmount(inv.amount)}
                    </span>
                  </p>
                  <p className="text-xs text-muted-foreground">
                    চুক্তির তারিখ: {formatBnDate(agreement.agreementDate)} ·
                    মেয়াদ শেষ: {formatBnDate(agreement.termEnd)} · মাসিক লাভ
                    ৳{formatBnAmount(Number(agreement.monthlyProfit) || 0)}
                  </p>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  {statusBadge(inv.status)}
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => setForm(agreement)}
                  >
                    ফর্মে বসান
                  </Button>
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => printAgreement(agreement)}
                  >
                    <Printer className="mr-1 h-3.5 w-3.5" /> আবার প্রিন্ট
                  </Button>
                  {inv.status === "AGREEMENT" && (
                    <Button
                      size="sm"
                      className="bg-teal-600 hover:bg-teal-700 text-white"
                      onClick={() => updateStatus(inv, "ACTIVE")}
                    >
                      বিনিয়োগ চলমান করুন
                    </Button>
                  )}
                  {inv.status === "ACTIVE" && (
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() => updateStatus(inv, "RETURNED")}
                    >
                      মূল টাকা ফেরত
                    </Button>
                  )}
                </div>
              </div>
            ))
          )}
        </CardContent>
      </Card>
    </div>
  )
}
