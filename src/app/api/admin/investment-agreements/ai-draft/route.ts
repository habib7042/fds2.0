import { NextRequest, NextResponse } from "next/server"
import { db } from "@/lib/db"

// AI assist for the investment agreement (বিনিয়োগ চুক্তিপত্র) wording.
// Admin-only. The Google Gemini API key is read server-side from the
// GEMINI_API_KEY or GOOGLE_API_KEY environment variable (set by the owner in
// Vercel project settings). The key is never sent to the client, never
// hardcoded, and never logged. Without a key this route returns a clear
// 503 and the template draft/print/submit keeps working without AI.
// AI output is only returned as editable text — nothing is saved here.

async function requireAdmin(request: NextRequest) {
  const authHeader = request.headers.get("authorization")
  if (!authHeader || !authHeader.startsWith("Bearer ")) return false

  const token = authHeader.substring(7)
  try {
    const decoded = Buffer.from(token, "base64").toString()
    const [adminId] = decoded.split(":")
    if (!adminId) return false
    const admin = await db.admin.findUnique({ where: { id: adminId } })
    return Boolean(admin)
  } catch {
    return false
  }
}

const clean = (value: unknown, max = 500): string =>
  typeof value === "string" ? value.trim().slice(0, max) : ""

export async function POST(request: NextRequest) {
  try {
    if (!(await requireAdmin(request))) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 })
    }

    const apiKey = process.env.GEMINI_API_KEY || process.env.GOOGLE_API_KEY
    if (!apiKey) {
      return NextResponse.json(
        {
          error:
            "Google API key এখনো সেট করা হয়নি। Vercel-এ GEMINI_API_KEY যোগ করলে AI দিয়ে শর্ত লেখা যাবে। ততক্ষণ টেমপ্লেটের খসড়াই ব্যবহার করুন।",
          code: "AI_KEY_NOT_SET",
        },
        { status: 503 }
      )
    }

    const body = await request.json()
    const fields = {
      agreementDate: clean(body.agreementDate, 10),
      representativeName: clean(body.representativeName, 120),
      representativeDesignation: clean(body.representativeDesignation, 120),
      secondPartyName: clean(body.secondPartyName, 120),
      fatherName: clean(body.fatherName, 120),
      address: clean(body.address, 500),
      amount: Number(body.amount) || 0,
      amountInWords: clean(body.amountInWords, 200),
      handoverDate: clean(body.handoverDate, 10),
      handoverMethod: clean(body.handoverMethod, 80),
      termStart: clean(body.termStart, 10),
      termEnd: clean(body.termEnd, 10),
      monthlyProfit: Number(body.monthlyProfit) || 0,
      returnDeadline: clean(body.returnDeadline, 10),
      lossLiability: clean(body.lossLiability, 1000),
      extraComment: clean(body.extraComment, 1000),
      existingClauses: clean(body.existingClauses, 6000),
    }

    const prompt = `তুমি ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটির বিনিয়োগ চুক্তিপত্রের সহকারী। সমিতি তার তহবিলের টাকা দ্বিতীয় পক্ষের কাছে বিনিয়োগ করে; দ্বিতীয় পক্ষ প্রতি মাসে নির্দিষ্ট লাভ সেই মাসের মধ্যেই জমা দেন এবং মেয়াদ শেষে সম্পূর্ণ মূল টাকা ফেরত দেন। তোমার কাজ শুধু নিচের ফর্মের তথ্য দিয়ে খুব সংক্ষেপে শর্তাবলি সাজানো।

ফর্মের তথ্য:
- চুক্তির তারিখ: ${fields.agreementDate || "(ফাঁকা)"}
- প্রথম পক্ষ: ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি, পক্ষে ${fields.representativeName || "(ফাঁকা)"}, পদবি ${fields.representativeDesignation || "(ফাঁকা)"}
- দ্বিতীয় পক্ষ: ${fields.secondPartyName || "(ফাঁকা)"}, পিতা: ${fields.fatherName || "(ফাঁকা)"}, ঠিকানা: ${fields.address || "(ফাঁকা)"}
- বিনিয়োগের পরিমাণ: ${fields.amount} টাকা (${fields.amountInWords || "কথায় লেখা নেই"})
- হস্তান্তরের তারিখ: ${fields.handoverDate || "(ফাঁকা)"}, মাধ্যম: ${fields.handoverMethod || "(ফাঁকা)"}
- মেয়াদ: ${fields.termStart || "(ফাঁকা)"} থেকে ${fields.termEnd || "(ফাঁকা)"} পর্যন্ত (১ বছর)
- মাসিক লাভ: নির্দিষ্ট ${fields.monthlyProfit} টাকা, প্রতিটি মাসের লাভ সেই মাসের মধ্যেই জমা দিয়ে প্রমাণ দিতে হবে
- মূল টাকা ফেরতের শেষ তারিখ: ${fields.returnDeadline || "(ফাঁকা)"}
- ক্ষতির দায় সম্পর্কে বলা হয়েছে: ${fields.lossLiability || "(এখনো ঠিক হয়নি — এই জায়গাটা ফাঁকা ডট লাইন রেখে দাও)"}
- অতিরিক্ত মন্তব্য/শর্ত (সমিতির পক্ষ থেকে লেখা): ${fields.extraComment || "(নেই)"}
${fields.existingClauses ? `\nবর্তমান খসড়া শর্তাবলি (এটাকে আরও সংক্ষেপ ও পরিষ্কার করে লেখো, অর্থ বদলাবে না):\n${fields.existingClauses}\n` : ""}
অবশ্যপালনীয় নিয়ম:
- পুরো লেখা বাংলায়। সমিতির নাম সবসময় “ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি” — “FDS” বা ইংরেজি নাম কখনোই নয়।
- ঠিকানা, নামসহ ফর্মে দেওয়া সব মান হুবহু যেমন আছে তেমনই রাখবে; অনুবাদ, বানান বদল বা নতুন করে সাজাবে না।
- তারিখ, টাকার অঙ্ক ও শর্তের নম্বর বাংলা সংখ্যায় (যেমন ২৫ ডিসেম্বর ২০২৬, ১,০০,০০০/- টাকা, ১. ২. ৩.)। টাকার পরিমাণ অঙ্কে ও কথায় দুটোই রাখবে।
- মাসিক লাভ নির্দিষ্ট অঙ্ক। নিজে থেকে “সর্বনিম্ন” বা “লাভ বেশি হলে বেশি হতে পারে” যোগ করবে না। অতিরিক্ত মন্তব্যে এমন শর্ত লেখা থাকলে শুধু তখনই তার অর্থের সঙ্গে মিলিয়ে লিখবে; মন্তব্যটি চুক্তিতে আলাদা শর্ত হিসেবে ছাপা হবে, তাই হুবহু আবার লিখবে না।
- শর্ত খুব সংক্ষেপ হবে: মোট ৫-৭টি শর্ত, প্রতিটি ১-২ লাইন। পুনরাবৃত্তি, বাড়তি আইনি বুলি বা অপ্রয়োজনীয় ব্যাখ্যা নয়। পুরো চুক্তি যেন স্ট্যাম্পের ফাঁকা জায়গাসহ এক পেজের মধ্যে হয়ে যায় — এক পেজে ধরানোই সবচেয়ে জরুরি, প্রয়োজনে কম গুরুত্বপূর্ণ কথা বাদ দেবে।
- শুধু ফর্মের তথ্য ও অতিরিক্ত মন্তব্যের ভিত্তিতে লিখবে। নতুন শর্ত, টাকার অঙ্ক, তারিখ বা পক্ষ বানাবে না। ফাঁকা তথ্যের জায়গায় ডট লাইন (................) রাখবে।
- শুধু নম্বর দেওয়া শর্তগুলো দাও; শিরোনাম, ভূমিকা বা ব্যাখ্যা নয়।`

    const model = process.env.GEMINI_MODEL || "gemini-2.5-flash"
    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": apiKey,
        },
        body: JSON.stringify({
          contents: [{ parts: [{ text: prompt }] }],
          generationConfig: { temperature: 0.3, maxOutputTokens: 1024 },
        }),
      }
    )

    if (!response.ok) {
      console.error("Gemini request failed with status", response.status)
      return NextResponse.json(
        {
          error:
            "AI দিয়ে লেখা তৈরি করা গেল না। API key ঠিক আছে কিনা দেখুন, অথবা টেমপ্লেটের খসড়া ব্যবহার করুন।",
          code: "AI_REQUEST_FAILED",
        },
        { status: 502 }
      )
    }

    const data = await response.json()
    const text: string =
      data?.candidates?.[0]?.content?.parts
        ?.map((part: { text?: string }) => part.text || "")
        .join("")
        .trim() || ""

    if (!text) {
      return NextResponse.json(
        {
          error: "AI কোনো লেখা ফেরত দেয়নি। আবার চেষ্টা করুন বা টেমপ্লেট ব্যবহার করুন।",
          code: "AI_EMPTY",
        },
        { status: 502 }
      )
    }

    const habibTypedMinimum =
      fields.extraComment.includes("সর্বনিম্ন") ||
      fields.existingClauses.includes("সর্বনিম্ন")
    const cleanedText = (habibTypedMinimum
      ? text
      : text
          .replace(/সর্বনিম্ন\s*/g, "")
          .replace(/,?\s*লাভ বেশি হলে বেশি হতে পারে/g, "")
    )
      .replace(/Friends Development Society\s*\(FDS\)/gi, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি")
      .replace(/Friends Development Society/gi, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি")
      .replace(/FDS\s*-?\s*এর/g, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটির")
      .replace(/\bFDS\b/g, "ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি")

    return NextResponse.json({ text: cleanedText })
  } catch (error) {
    console.error("AI agreement draft error:", error)
    return NextResponse.json(
      { error: "Internal server error" },
      { status: 500 }
    )
  }
}
