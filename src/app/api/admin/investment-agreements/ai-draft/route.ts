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

    const prompt = `তুমি বাংলাদেশের একটি সমিতির (ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি) বিনিয়োগ চুক্তিপত্রের শর্তাবলি বাংলায় খসড়া করছো।

নিচের তথ্য অনুযায়ী চুক্তির শর্তাবলি সুন্দর, পরিষ্কার ও আইনি ধাঁচের বাংলায় লিখে দাও:
- চুক্তির তারিখ: ${fields.agreementDate || "(ফাঁকা)"}
- প্রথম পক্ষ: ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি, পক্ষে ${fields.representativeName || "(ফাঁকা)"}, পদবি ${fields.representativeDesignation || "(ফাঁকা)"}
- দ্বিতীয় পক্ষ: ${fields.secondPartyName || "(ফাঁকা)"}, পিতা: ${fields.fatherName || "(ফাঁকা)"}, ঠিকানা: ${fields.address || "(ফাঁকা)"}
- বিনিয়োগের পরিমাণ: ${fields.amount} টাকা (${fields.amountInWords || "কথায় লেখা নেই"})
- হস্তান্তরের তারিখ: ${fields.handoverDate || "(ফাঁকা)"}, মাধ্যম: ${fields.handoverMethod || "(ফাঁকা)"}
- মেয়াদ: ${fields.termStart || "(ফাঁকা)"} থেকে ${fields.termEnd || "(ফাঁকা)"} পর্যন্ত (১ বছর)
- মাসিক লাভ: নির্দিষ্ট ${fields.monthlyProfit} টাকা, প্রতিটি মাসের লাভ সেই মাসের মধ্যেই জমা দিয়ে প্রমাণ দিতে হবে
- মূল টাকা ফেরতের শেষ তারিখ: ${fields.returnDeadline || "(ফাঁকা)"}
- ক্ষতির দায় সম্পর্কে বলা হয়েছে: ${fields.lossLiability || "(এখনো ঠিক হয়নি — এই জায়গাটা ফাঁকা ডট লাইন রেখে দাও)"}
${fields.existingClauses ? `\nবর্তমান খসড়া শর্তাবলি (এটাকে পরিমার্জন করে আরও ভালো করে লেখো):\n${fields.existingClauses}\n` : ""}
নিয়ম:
- শুধু শর্তাবলি লেখো, প্রতিটি শর্ত আলাদা লাইনে, বাংলা সংখ্যায় নম্বর দিয়ে (১. ২. ৩. ...)।
- মোট ৬-৮টি শর্ত রাখো: বিনিয়োগ ও হস্তান্তর, মেয়াদ, মাসিক লাভ, মূল টাকা ফেরত, বিলম্ব ও ক্ষতির দায়, মেয়াদের আগে শেষ করা ও মতভেদ মীমাংসা।
- টাকার অঙ্ক বাংলা সংখ্যায় ও কথায় দুটোই রাখো।
- যেসব তথ্য ফাঁকা, সেখানে নতুন তথ্য বানাবে না — ডট লাইন (................) রেখে দাও।
- পুরো লেখাটা বাংলায় হবে। সমিতির নাম সবসময় বাংলায় “ফ্রেন্ডস ডেভেলপমেন্ট সোসাইটি” লিখবে — “FDS” বা ইংরেজিতে “Friends Development Society” কখনোই লিখবে না।
- তারিখ ও সব সংখ্যা বাংলা সংখ্যায় লিখবে (যেমন: ২৫ ডিসেম্বর ২০২৬), ইংরেজি সংখ্যা ব্যবহার করবে না।
- মাসিক লাভ নির্দিষ্ট অঙ্ক হিসেবে লিখবে। নিজে থেকে “সর্বনিম্ন” শব্দ বা “লাভ বেশি হলে বেশি হতে পারে” জাতীয় কথা যোগ করবে না।
- অতিরিক্ত মন্তব্য/শর্ত আলাদাভাবে চুক্তিতে ছাপা হবে, তাই সেটা শর্তের ভেতরে আবার লিখবে না।
- শিরোনাম, ভূমিকা বা ব্যাখ্যা লিখবে না; শুধু নম্বর দেওয়া শর্তগুলো দাও।`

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
          generationConfig: { temperature: 0.4, maxOutputTokens: 2048 },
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
