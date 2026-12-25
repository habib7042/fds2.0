import { NextRequest, NextResponse } from "next/server"
import { db } from "@/lib/db"

// Investment agreement (বিনিয়োগ চুক্তিপত্র) records are kept in the existing
// Investment table — no schema change. The full agreement fields are stored
// as JSON in `description` behind the AGREEMENT_V1: marker, and the record is
// created with status "AGREEMENT" so it does NOT deduct from the fund total
// (the dashboard only subtracts ACTIVE investments). When the money is
// actually handed over, the admin activates it via the existing
// PATCH /api/admin/investments/[id] endpoint (status -> ACTIVE), and marks it
// RETURNED when the principal comes back.

const AGREEMENT_MARKER = "AGREEMENT_V1:"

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

const clean = (value: unknown, max = 300): string =>
  typeof value === "string" ? value.trim().slice(0, max) : ""

const isValidDate = (value: string) =>
  /^\d{4}-\d{2}-\d{2}$/.test(value) && !Number.isNaN(Date.parse(value))

export async function POST(request: NextRequest) {
  try {
    if (!(await requireAdmin(request))) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 })
    }

    const body = await request.json()

    const agreement = {
      agreementDate: clean(body.agreementDate, 10),
      representativeName: clean(body.representativeName, 120),
      representativeDesignation: clean(body.representativeDesignation, 120),
      secondPartyName: clean(body.secondPartyName, 120),
      fatherName: clean(body.fatherName, 120),
      address: clean(body.address, 500),
      nid: clean(body.nid, 40),
      mobile: clean(body.mobile, 30),
      amount: Number(body.amount),
      handoverDate: clean(body.handoverDate, 10),
      handoverMethod: clean(body.handoverMethod, 80),
      termStart: clean(body.termStart, 10),
      termEnd: clean(body.termEnd, 10),
      monthlyProfit: Number(body.monthlyProfit),
      returnDeadline: clean(body.returnDeadline, 10),
      lossLiability: clean(body.lossLiability, 1000),
      extraComment: clean(body.extraComment, 1000),
      witness1Name: clean(body.witness1Name, 120),
      witness1Mobile: clean(body.witness1Mobile, 30),
      witness2Name: clean(body.witness2Name, 120),
      witness2Mobile: clean(body.witness2Mobile, 30),
      aiClauses: clean(body.aiClauses, 8000),
    }

    if (!agreement.secondPartyName) {
      return NextResponse.json(
        { error: "দ্বিতীয় পক্ষের নাম আবশ্যক" },
        { status: 400 }
      )
    }
    if (!Number.isFinite(agreement.amount) || agreement.amount <= 0) {
      return NextResponse.json(
        { error: "বিনিয়োগের পরিমাণ সঠিকভাবে দিন" },
        { status: 400 }
      )
    }
    if (!Number.isFinite(agreement.monthlyProfit) || agreement.monthlyProfit < 0) {
      return NextResponse.json(
        { error: "মাসিক লাভের পরিমাণ সঠিকভাবে দিন" },
        { status: 400 }
      )
    }
    for (const field of [
      "agreementDate",
      "handoverDate",
      "termStart",
      "termEnd",
      "returnDeadline",
    ] as const) {
      if (agreement[field] && !isValidDate(agreement[field])) {
        return NextResponse.json(
          { error: "তারিখ সঠিকভাবে দিন" },
          { status: 400 }
        )
      }
    }

    const investment = await db.investment.create({
      data: {
        amount: agreement.amount,
        project: `বিনিয়োগ চুক্তিপত্র — ${agreement.secondPartyName}`,
        status: "AGREEMENT",
        date: agreement.agreementDate
          ? new Date(`${agreement.agreementDate}T00:00:00`)
          : new Date(),
        description: AGREEMENT_MARKER + JSON.stringify(agreement),
      },
    })

    return NextResponse.json(investment)
  } catch (error) {
    console.error("Admin create investment agreement error:", error)
    return NextResponse.json(
      { error: "Internal server error" },
      { status: 500 }
    )
  }
}
