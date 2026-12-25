"use client"

import { useEffect, useState } from "react"
import { useRouter } from "next/navigation"
import { motion, AnimatePresence } from "framer-motion"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { Badge } from "@/components/ui/badge"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogFooter, DialogTrigger } from "@/components/ui/dialog"
import { Alert, AlertDescription } from "@/components/ui/alert"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Sheet, SheetContent, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet"
import { Menu, LogOut, UserPlus, CreditCard, Users, TrendingUp, AlertCircle, FileText, Search, Wallet, Eye, BarChart2, Briefcase, ScrollText } from "lucide-react"
import InvestmentAgreement from "@/components/admin/investment-agreement"
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, PieChart, Pie, Cell } from "recharts"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { toast } from "sonner"
import { Progress } from "@/components/ui/progress"

interface FundAdjustment {
  id: string
  type: "CHARGE" | "INTEREST"
  amount: number
  date: string
  description?: string
}

interface Adjustment {
  id: string
  memberId: string
  type: "CHARGE" | "INTEREST"
  amount: number
  date: string
  description?: string
}

interface Member {
  id: string
  accountNumber: string
  name: string
  phone?: string
  email?: string
  address?: string
  dob?: string
  nid?: string
  fatherName?: string
  motherName?: string
  maritalStatus?: string
  nomineeName?: string
  nomineeNid?: string
  nomineeRelation?: string
  profileImage?: string
  nomineeImage?: string
  createdAt: string
  contributions: Contribution[]
  adjustments: Adjustment[]
}

interface Contribution {
  id: string
  memberId: string
  month: string
  year: number
  amount: number
  paymentDate: string
  description?: string
}

interface Poll {
  id: string
  question: string
  options: PollOption[]
  isActive: boolean
  createdAt: string
  _count: {
    votes: number
  }
}

interface PollOption {
  id: string
  text: string
  _count: {
    votes: number
  }
}

interface AdminLoan {
  id: string
  amount: number
  purpose: string
  status: "PENDING" | "APPROVED" | "REJECTED" | "PAID"
  createdAt: string
  member: {
    name: string
    accountNumber: string
  }
}

interface Investment {
  id: string
  amount: number
  project: string
  status: "ACTIVE" | "RETURNED" | "AGREEMENT"
  date: string
  description?: string
  createdAt: string
}

export default function AdminDashboard() {
  const [members, setMembers] = useState<Member[]>([])
  const [filteredMembers, setFilteredMembers] = useState<Member[]>([])
  const [polls, setPolls] = useState<Poll[]>([])
  const [adminLoans, setAdminLoans] = useState<AdminLoan[]>([])
  const [fundAdjustments, setFundAdjustments] = useState<FundAdjustment[]>([])
  const [investments, setInvestments] = useState<Investment[]>([])
  const [showAddInvestment, setShowAddInvestment] = useState(false)
  const [newInvestment, setNewInvestment] = useState({ amount: "", project: "", description: "" })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState("")
  const [showAddMember, setShowAddMember] = useState(false)
  const [showAddContribution, setShowAddContribution] = useState(false)
  const [showCreatePoll, setShowCreatePoll] = useState(false)
  const [searchQuery, setSearchQuery] = useState("")
  const [selectedMember, setSelectedMember] = useState<Member | null>(null)
  const router = useRouter()

  const [newMember, setNewMember] = useState({
    name: "",
    phone: "",
    email: "",
    address: ""
  })

  const [newContribution, setNewContribution] = useState({
    memberId: "",
    month: "",
    year: new Date().getFullYear(),
    amount: "",
    description: ""
  })

  const [newPoll, setNewPoll] = useState({
    question: "",
    options: ["", ""]
  })

  const [adjustment, setAdjustment] = useState({
      type: "",
      amount: "",
      description: "",
      target: "all",
      memberId: ""
  })

  const [matrixEdit, setMatrixEdit] = useState<{
    member: Member
    month: string
    monthName: string
    year: number
    existingAmount: number | null
  } | null>(null)
  const [matrixAmount, setMatrixAmount] = useState("")
  const [matrixSaving, setMatrixSaving] = useState(false)
  const [matrixError, setMatrixError] = useState("")
  const [selectedYear, setSelectedYear] = useState<number>(new Date().getFullYear())
  const [selectedMonth, setSelectedMonth] = useState<string>("all")
  const [generatingPDF, setGeneratingPDF] = useState<string | null>(null)

  useEffect(() => {
    checkAuth()
    fetchMembers()
    fetchPolls()
    fetchFundAdjustments()
    fetchAdminLoans()
    fetchInvestments()
  }, [])

  const fetchInvestments = async () => {
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/investments", {
        headers: { Authorization: `Bearer ${token}` }
      })
      if (response.ok) {
        const data = await response.json()
        setInvestments(data)
      }
    } catch (err) {
      console.error("Failed to fetch investments")
    }
  }

  const handleUpdateInvestmentStatus = async (id: string, status: string) => {
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch(`/api/admin/investments/${id}`, {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({ status })
      })

      if (response.ok) {
        toast.success(`বিনিয়োগ স্ট্যাটাস আপডেট হয়েছে`)
        fetchInvestments()
      } else {
        toast.error("স্ট্যাটাস আপডেট করতে সমস্যা হয়েছে")
      }
    } catch (err) {
      toast.error("নেটওয়ার্ক সমস্যা")
    }
  }

  const handleAddInvestment = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/investments", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify(newInvestment)
      })

      if (response.ok) {
        toast.success("নতুন বিনিয়োগ যোগ করা হয়েছে")
        setShowAddInvestment(false)
        setNewInvestment({ amount: "", project: "", description: "" })
        fetchInvestments()
      } else {
        toast.error("বিনিয়োগ যোগ করতে সমস্যা হয়েছে")
      }
    } catch (err) {
      toast.error("নেটওয়ার্ক সমস্যা")
    }
  }

  const fetchAdminLoans = async () => {
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/loans", {
        headers: { Authorization: `Bearer ${token}` }
      })
      if (response.ok) {
        const data = await response.json()
        setAdminLoans(data)
      }
    } catch (err) {
      console.error("Failed to fetch admin loans")
    }
  }

  const handleUpdateLoanStatus = async (id: string, status: string) => {
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/loans", {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({ id, status })
      })

      if (response.ok) {
        toast.success(`লোনের স্ট্যাটাস ${status} করা হয়েছে`)
        fetchAdminLoans()
      } else {
        toast.error("স্ট্যাটাস আপডেট করতে সমস্যা হয়েছে")
      }
    } catch (err) {
      toast.error("নেটওয়ার্ক সমস্যা")
    }
  }

  useEffect(() => {
    if (searchQuery) {
      const lowerQuery = searchQuery.toLowerCase()
      setFilteredMembers(members.filter(m =>
        m.name.toLowerCase().includes(lowerQuery) ||
        m.accountNumber.includes(lowerQuery) ||
        m.phone?.includes(lowerQuery)
      ))
    } else {
      setFilteredMembers(members)
    }
  }, [searchQuery, members])

  const checkAuth = () => {
    const token = localStorage.getItem("adminToken")
    if (!token) {
      router.push("/")
    }
  }

  const fetchMembers = async () => {
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/members", {
        headers: {
          Authorization: `Bearer ${token}`
        }
      })

      if (response.ok) {
        const data = await response.json()
        setMembers(data)
        setFilteredMembers(data)
      } else {
        setError("Failed to fetch members")
      }
    } catch (err) {
      setError("Network error occurred")
    } finally {
      setLoading(false)
    }
  }

  const fetchPolls = async () => {
    try {
      const response = await fetch("/api/admin/polls")
      if (response.ok) {
        const data = await response.json()
        setPolls(data)
      }
    } catch (err) {
      console.error("Failed to fetch polls")
    }
  }

  const fetchFundAdjustments = async () => {
    try {
        const response = await fetch("/api/admin/adjustments")
        if (response.ok) {
            setFundAdjustments(await response.json())
        }
    } catch (e) {
        console.error("Failed to fetch fund adjustments")
    }
  }

  const handleAddMember = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/members", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify(newMember)
      })

      if (response.ok) {
        setShowAddMember(false)
        setNewMember({ name: "", phone: "", email: "", address: "" })
        fetchMembers()
      } else {
        const { error } = await response.json()
        setError(error || "Failed to add member")
      }
    } catch (err) {
      setError("Network error occurred")
    }
  }

  const handleAddContribution = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/contributions", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
          ...newContribution,
          amount: parseFloat(newContribution.amount)
        })
      })

      if (response.ok) {
        setShowAddContribution(false)
        setNewContribution({
          memberId: "",
          month: "",
          year: new Date().getFullYear(),
          amount: "",
          description: ""
        })
        fetchMembers()
      } else {
        const { error } = await response.json()
        setError(error || "Failed to add contribution")
      }
    } catch (err) {
      setError("Network error occurred")
    }
  }

  // Payment-matrix cell editing: blank cells create a contribution through
  // the existing POST /api/admin/contributions endpoint (same one the
  // "চাঁদা যোগ" dialog uses, including its SMS notification). That endpoint
  // rejects a duplicate member+month+year and there is no update endpoint,
  // so an already-paid cell is shown read-only here.
  const openMatrixCell = (
    member: Member,
    monthInfo: { month: string; monthName: string; year: number },
    paid?: Contribution
  ) => {
    const latest = [...member.contributions].sort(
      (a, b) => b.year - a.year || b.month.localeCompare(a.month)
    )[0]
    setMatrixEdit({
      member,
      month: monthInfo.month,
      monthName: monthInfo.monthName,
      year: monthInfo.year,
      existingAmount: paid ? paid.amount : null,
    })
    // Prefill: existing amount, else the member's latest amount, else the
    // standard monthly contribution (1000, per the policy page).
    setMatrixAmount(String(paid ? paid.amount : latest ? latest.amount : 1000))
    setMatrixError("")
  }

  const handleMatrixSave = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!matrixEdit || matrixEdit.existingAmount !== null) return
    const amount = parseFloat(matrixAmount)
    if (!amount || amount <= 0) {
      setMatrixError("সঠিক পরিমাণ দিন")
      return
    }
    setMatrixSaving(true)
    setMatrixError("")
    try {
      const token = localStorage.getItem("adminToken")
      const response = await fetch("/api/admin/contributions", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          memberId: matrixEdit.member.id,
          month: matrixEdit.month,
          year: matrixEdit.year,
          amount,
          description: "",
        }),
      })
      if (response.ok) {
        toast.success(`${matrixEdit.member.name} — ${matrixEdit.monthName} ${toBengaliNumber(matrixEdit.year)} চাঁদা জমা হয়েছে`)
        setMatrixEdit(null)
        fetchMembers()
      } else {
        const data = await response.json().catch(() => ({}))
        if (response.status === 400 && String(data.error || "").includes("already exists")) {
          setMatrixError("এই মাসের চাঁদা ইতিমধ্যে জমা আছে")
          fetchMembers()
        } else if (response.status === 401) {
          setMatrixError("লগইন মেয়াদ শেষ — আবার লগইন করুন")
        } else {
          setMatrixError("চাঁদা জমা করা যায়নি, আবার চেষ্টা করুন")
        }
      }
    } catch (err) {
      setMatrixError("নেটওয়ার্ক ত্রুটি — আবার চেষ্টা করুন")
    } finally {
      setMatrixSaving(false)
    }
  }

  const handleCreatePoll = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const response = await fetch("/api/admin/polls", {
        method: "POST",
        body: JSON.stringify(newPoll)
      })

      if (response.ok) {
        setShowCreatePoll(false)
        setNewPoll({ question: "", options: ["", ""] })
        toast.success("পোল তৈরি করা হয়েছে")
        fetchPolls()
      } else {
        toast.error("পোল তৈরি করতে ব্যর্থ")
      }
    } catch (e) {
      toast.error("নেটওয়ার্ক ত্রুটি")
    }
  }

  const handleEndPoll = async (pollId: string) => {
    try {
      const response = await fetch("/api/admin/polls", {
        method: "PATCH",
        body: JSON.stringify({ id: pollId, isActive: false })
      })

      if (response.ok) {
        toast.success("পোল বন্ধ করা হয়েছে")
        fetchPolls()
      } else {
        toast.error("পোল বন্ধ করতে ব্যর্থ")
      }
    } catch (e) {
      toast.error("নেটওয়ার্ক ত্রুটি")
    }
  }

  const handleFinancialAdjustment = async (e: React.FormEvent) => {
      e.preventDefault()
      if (!adjustment.type || !adjustment.amount) {
          toast.error("অনুগ্রহ করে তথ্য পূরণ করুন")
          return
      }

      try {
          const token = localStorage.getItem("adminToken")
          const res = await fetch("/api/admin/adjustments", {
              method: "POST",
              headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
              body: JSON.stringify(adjustment)
          })
          if (res.ok) {
              toast.success("সফলভাবে সম্পন্ন হয়েছে")
              setAdjustment({ type: "", amount: "", description: "", target: "all", memberId: "" })
              fetchFundAdjustments()
              if (adjustment.target !== 'all') fetchMembers()
          } else {
              toast.error("ব্যর্থ হয়েছে")
          }
      } catch (e) {
          toast.error("ত্রুটি হয়েছে")
      }
  }

  const handleLogout = () => {
    localStorage.removeItem("adminToken")
    router.push("/")
  }

  const toBengaliNumber = (num: number | string) => {
    if (num === undefined || num === null) return "০"
    const bengaliDigits = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
    return num.toString().replace(/\d/g, (d) => bengaliDigits[parseInt(d)]);
  }

  const getMonthName = (month: string) => {
    const months: { [key: string]: string } = {
      "01": "জানুয়ারি", "02": "ফেব্রুয়ারি", "03": "মার্চ", "04": "এপ্রিল",
      "05": "মে", "06": "জুন", "07": "জুলাই", "08": "আগস্ট",
      "09": "সেপ্টেম্বর", "10": "অক্টোবর", "11": "নভেম্বর", "12": "ডিসেম্বর"
    }
    return months[month] || month
  }

  const getFilteredMonths = (): { month: string; year: number; monthName: string; key: string }[] => {
    const months: { month: string; year: number; monthName: string; key: string }[] = []
    const currentYear = selectedYear || new Date().getFullYear()
    const startMonth = selectedMonth && selectedMonth !== "all" ? parseInt(selectedMonth) : 1
    const endMonth = selectedMonth && selectedMonth !== "all" ? parseInt(selectedMonth) : 12
    
    for (let month = startMonth; month <= endMonth; month++) {
      const monthStr = String(month).padStart(2, '0')
      months.push({
        month: monthStr,
        year: currentYear,
        monthName: getMonthName(monthStr),
        key: `${currentYear}-${monthStr}`
      })
    }
    return months
  }

  // Current month/year in Asia/Dhaka, matching contribution month ("MM") / year fields
  const getCurrentMonthYear = () => {
    const parts = new Intl.DateTimeFormat('en-CA', {
      timeZone: 'Asia/Dhaka',
      year: 'numeric',
      month: '2-digit',
    }).formatToParts(new Date())
    const month = parts.find(p => p.type === 'month')?.value || String(new Date().getMonth() + 1).padStart(2, '0')
    const year = parseInt(parts.find(p => p.type === 'year')?.value || String(new Date().getFullYear()))
    return { month, year }
  }

  // Stat cards: জমা (চলতি মাস) = only this month's deposits;
  // বকেয়া সদস্য = members with no contribution this month.
  // (Previously this reused the payment-matrix filter, which defaults to
  // all 12 months, so it showed the whole year's total.)
  const getPaymentStats = () => {
    const { month: currentMonth, year: currentYear } = getCurrentMonthYear()
    let paidMembers = 0
    let unpaidMembers = 0
    let totalAmount = 0

    members.forEach(member => {
      const payment = member.contributions.find(
        c => c.month === currentMonth && c.year === currentYear
      )
      if (payment) {
        paidMembers++
        totalAmount += payment.amount
      } else {
        unpaidMembers++
      }
    })

    return { paidMembers, unpaidMembers, totalAmount }
  }

  const getTotalFund = () => {
    const contributions = members.reduce((sum, member) => {
      return sum + member.contributions.reduce((mSum, c) => mSum + c.amount, 0);
    }, 0);

    const globalAdjustments = fundAdjustments.reduce((sum, adj) => {
        return adj.type === 'INTEREST' ? sum + adj.amount : sum - adj.amount
    }, 0);

    const personalAdjustments = members.reduce((sum, member) => {
        return sum + (member.adjustments || []).reduce((mSum, adj) => {
             return adj.type === 'INTEREST' ? mSum + adj.amount : mSum - adj.amount
        }, 0)
    }, 0);

    const activeLoans = adminLoans.reduce((sum, loan) => {
        return loan.status === 'APPROVED' ? sum + loan.amount : sum
    }, 0)

    const activeInvestments = investments.reduce((sum, inv) => {
        return inv.status === 'ACTIVE' ? sum + inv.amount : sum
    }, 0)

    return contributions + globalAdjustments + personalAdjustments - activeLoans - activeInvestments;
  }

  const getMonthlyData = () => {
    const data: { name: string; total: number }[] = []
    const today = new Date()

    // Generate last 6 months
    for (let i = 5; i >= 0; i--) {
      const d = new Date(today.getFullYear(), today.getMonth() - i, 1)
      const monthStr = String(d.getMonth() + 1).padStart(2, '0')
      const year = d.getFullYear()
      const name = `${getMonthName(monthStr)} ${toBengaliNumber(year)}`

      let total = 0
      members.forEach(member => {
        member.contributions.forEach(c => {
          if (c.month === monthStr && c.year === year) {
            total += c.amount
          }
        })
      })

      data.push({ name, total })
    }
    return data
  }

  const getCurrentMonthPaymentData = () => {
    const { month: currentMonth, year: currentYear } = getCurrentMonthYear()

    let paid = 0
    let unpaid = 0

    members.forEach(member => {
       const hasPaid = member.contributions.some(c => c.month === currentMonth && c.year === currentYear)
       if (hasPaid) paid++
       else unpaid++
    })

    return [
      { name: 'পরিশোধিত', value: paid },
      { name: 'বকেয়া', value: unpaid }
    ]
  }

  const PIE_COLORS = ['#16a34a', '#dc2626'];

  const generateMemberPDF = async (member: Member) => {
    setGeneratingPDF(member.id)
    try {
      const printWindow = window.open('', '_blank')
      if (!printWindow) throw new Error('Unable to open print window')

      const totalContributions = member.contributions.reduce((sum, c) => sum + c.amount, 0)

      // Calculate Personal Adjustments
      const personalAdjSum = (member.adjustments || []).reduce((sum, adj) => {
        return adj.type === 'INTEREST' ? sum + adj.amount : sum - adj.amount
      }, 0)

      // Calculate Share of Global Adjustments
      // Note: This matches the Member Dashboard logic
      const globalAdjSum = fundAdjustments.reduce((sum, adj) => {
        return adj.type === 'INTEREST' ? sum + adj.amount : sum - adj.amount
      }, 0)
      const share = members.length > 0 ? globalAdjSum / members.length : 0

      const totalBalance = totalContributions + personalAdjSum + share

      const htmlContent = `
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="UTF-8">
          <title>হিসাব স্টেটমেন্ট - ${member.name}</title>
          <style>
            @import url('https://fonts.googleapis.com/css2?family=Noto+Sans+Bengali:wght@400;500;600;700&display=swap');
            body {
              font-family: 'Noto Sans Bengali', sans-serif;
              padding: 0;
              margin: 0;
              background-color: #f0f2f5;
              -webkit-print-color-adjust: exact !important;
              print-color-adjust: exact !important;
            }
            .page {
              background: white;
              width: 210mm;
              min-height: 297mm;
              margin: 20px auto;
              padding: 40px;
              box-shadow: 0 0 10px rgba(0,0,0,0.1);
              position: relative;
              box-sizing: border-box;
              border: 10px solid transparent;
              border-image: linear-gradient(to right, #16a34a, #15803d) 1;
            }
            .watermark {
              position: absolute;
              top: 50%;
              left: 50%;
              transform: translate(-50%, -50%) rotate(-45deg);
              font-size: 120px;
              color: rgba(22, 163, 74, 0.08);
              font-weight: 800;
              pointer-events: none;
              white-space: nowrap;
              z-index: 0;
              border: 5px solid rgba(22, 163, 74, 0.1);
              padding: 20px 50px;
              border-radius: 20px;
            }
            @media print {
              body { background: none; margin: 0; }
              .page { margin: 0; width: 100%; box-shadow: none; border-width: 5px; }
            }
            .header-banner {
              background: linear-gradient(135deg, #16a34a 0%, #047857 100%);
              color: white;
              padding: 35px;
              border-radius: 4px;
              margin-bottom: 40px;
              display: flex;
              justify-content: space-between;
              align-items: center;
              position: relative;
              z-index: 1;
              box-shadow: 0 4px 15px rgba(22, 163, 74, 0.2);
            }
            .brand h1 {
              margin: 0;
              font-size: 32px;
              font-weight: 800;
              letter-spacing: -0.5px;
              text-shadow: 1px 1px 2px rgba(0,0,0,0.1);
            }
            .brand p {
              margin: 5px 0 0;
              font-size: 14px;
              opacity: 0.95;
            }
            .statement-title {
              text-align: right;
            }
            .statement-title h2 {
              margin: 0;
              font-size: 24px;
              font-weight: 700;
              text-transform: uppercase;
              letter-spacing: 2px;
              opacity: 1;
              text-shadow: 1px 1px 2px rgba(0,0,0,0.1);
            }
            .statement-title p {
              margin: 5px 0 0;
              font-size: 12px;
              font-weight: 600;
              color: rgba(255, 255, 255, 0.95);
            }
            .content {
              position: relative;
              z-index: 1;
            }
            .info-grid {
              display: grid;
              grid-template-columns: 1.5fr 1fr;
              gap: 50px;
              margin-bottom: 40px;
            }
            .info-box {
              padding: 20px;
              background: #fcfcfc;
              border-radius: 8px;
              border-left: 4px solid #16a34a;
              box-shadow: 0 2px 5px rgba(0,0,0,0.02);
            }
            .info-box h3 {
              font-size: 12px;
              text-transform: uppercase;
              color: #16a34a;
              border-bottom: 1px solid #e2e8f0;
              padding-bottom: 6px;
              margin-bottom: 10px;
              letter-spacing: 1px;
              font-weight: 700;
            }
            .info-row {
              display: flex;
              margin-bottom: 4px;
              font-size: 11px;
              color: #334155;
            }
            .info-row span:first-child {
              width: 100px;
              color: #64748b;
              font-weight: 600;
            }
            .info-row strong {
              color: #0f172a;
              font-weight: 700;
            }
            table {
              width: 100%;
              border-collapse: separate;
              border-spacing: 0;
              font-size: 11px;
              margin-bottom: 20px;
              border: 1px solid #e2e8f0;
              border-radius: 8px;
              overflow: hidden;
            }
            th {
              background-color: #16a34a;
              color: white;
              font-weight: 600;
              text-align: left;
              padding: 8px 10px;
              text-transform: uppercase;
              font-size: 11px;
              letter-spacing: 0.5px;
            }
            td {
              padding: 6px 10px;
              border-bottom: 1px solid #e2e8f0;
              color: #334155;
            }
            tr:last-child td {
              border-bottom: none;
            }
            tr:nth-child(even) {
              background-color: #f8fafc;
            }
            tr:hover {
              background-color: #f0fdf4;
            }
            .amount {
              text-align: right;
              font-family: monospace;
              font-size: 11px;
              font-weight: 700;
            }
            .summary-box {
              background: #f0fdf4;
              border: 2px solid #16a34a;
              border-radius: 12px;
              padding: 15px;
              margin-top: 20px;
              break-inside: avoid;
              box-shadow: 0 4px 10px rgba(22, 163, 74, 0.05);
            }
            .summary-row {
              display: flex;
              justify-content: space-between;
              padding: 4px 0;
              font-size: 12px;
              color: #334155;
            }
            .summary-row.total {
              border-top: 2px dashed #16a34a;
              margin-top: 15px;
              padding-top: 15px;
              font-weight: 800;
              font-size: 20px;
              color: #16a34a;
            }
            .footer {
              margin-top: 60px;
              text-align: center;
              font-size: 12px;
              color: #64748b;
              border-top: 1px solid #e2e8f0;
              padding-top: 30px;
            }
            .footer p:last-child {
              font-weight: 600;
              color: #16a34a;
              margin-top: 5px;
            }
          </style>
        </head>
        <body>
          <div class="page">
            <div class="watermark">FDS OFFICIAL</div>

            <div class="header-banner">
              <div class="brand">
                <h1>Friends Development Society</h1>
                <p>বন্ধুত্ব ও সহযোগিতার এক অনন্য বন্ধন</p>
              </div>
              <div class="statement-title">
                <h2>হিসাব বিবরণী</h2>
                <p>প্রিন্ট: ${new Date().toLocaleString('bn-BD')}</p>
              </div>
            </div>

            <div class="content">
              <div class="info-grid">
                <div class="info-box">
                  <h3>সদস্যের তথ্য</h3>
                  <div class="info-row">
                    <span>নাম:</span>
                    <strong>${member.name}</strong>
                  </div>
                  <div class="info-row">
                    <span>একাউন্ট নম্বর:</span>
                    <strong>${toBengaliNumber(member.accountNumber)}</strong>
                  </div>
                  <div class="info-row">
                    <span>মোবাইল:</span>
                    <span>${toBengaliNumber(member.phone || 'N/A')}</span>
                  </div>
                  <div class="info-row">
                    <span>ঠিকানা:</span>
                    <span>${member.address || 'N/A'}</span>
                  </div>
                </div>
                <div class="info-box">
                  <h3>সারসংক্ষেপ</h3>
                  <div class="info-row">
                    <span>মোট জমা:</span>
                    <span class="amount" style="color: #16a34a">৳${toBengaliNumber(totalContributions)}</span>
                  </div>
                  <div class="info-row">
                    <span>মুনাফা/চার্জ:</span>
                    <span class="amount" style="color: ${personalAdjSum + share >= 0 ? '#16a34a' : '#dc2626'}">
                      ৳${toBengaliNumber((personalAdjSum + share).toFixed(2))}
                    </span>
                  </div>
                </div>
              </div>

          <div class="table-container">
            <h3>সাম্প্রতিক লেনদেন</h3>
            <table>
              <thead>
                <tr>
                  <th>তারিখ</th>
                  <th>বিবরণ</th>
                  <th>মাস ও বছর</th>
                  <th style="text-align: right">পরিমাণ</th>
                </tr>
              </thead>
              <tbody>
                ${member.contributions.map(c => `
                  <tr>
                    <td>${new Date(c.paymentDate).toLocaleDateString('bn-BD')}</td>
                    <td>মাসিক চাঁদা</td>
                    <td>${getMonthName(c.month)} ${toBengaliNumber(c.year)}</td>
                    <td class="amount">৳${toBengaliNumber(c.amount)}</td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>

          <div class="summary-box">
            <div class="summary-row">
              <span>মোট চাঁদা</span>
              <span class="amount">৳${toBengaliNumber(totalContributions)}</span>
            </div>
            <div class="summary-row">
              <span>ব্যক্তিগত মুনাফা/চার্জ</span>
              <span class="amount" style="color: ${personalAdjSum >= 0 ? 'inherit' : '#dc2626'}">
                ৳${toBengaliNumber(personalAdjSum.toFixed(2))}
              </span>
            </div>
            <div class="summary-row">
              <span>গ্লোবাল মুনাফা/চার্জ (শেয়ার)</span>
              <span class="amount" style="color: ${share >= 0 ? 'inherit' : '#dc2626'}">
                ৳${toBengaliNumber(share.toFixed(2))}
              </span>
            </div>
            <div class="summary-row total">
              <span>সর্বমোট স্থিতি</span>
              <span class="amount">৳${toBengaliNumber(totalBalance.toFixed(2))}</span>
            </div>
          </div>

          <div class="footer">
            <p>এই স্টেটমেন্টটি কম্পিউটার দ্বারা প্রস্তুতকৃত এবং এর জন্য কোনো স্বাক্ষরের প্রয়োজন নেই।</p>
            <p>© ${new Date().getFullYear()} Friends Development Society (FDS)</p>
          </div>
          </div>
          </div>

          <script>window.print();</script>
        </body>
        </html>
      `
      printWindow.document.write(htmlContent)
      printWindow.document.close()
    } catch (error) {
      console.error(error)
      setError('PDF generation failed')
    } finally {
      setGeneratingPDF(null)
    }
  }

  if (loading) return <div className="flex h-screen items-center justify-center">Loading...</div>

  return (
    <div className="min-h-screen pb-20 md:pb-8">
      {/* Mobile Header */}
      <div className="md:hidden flex items-center justify-between p-4 border-b border-white/50 dark:border-white/10 bg-white/70 dark:bg-slate-950/70 backdrop-blur-xl sticky top-0 z-20 shadow-md shadow-emerald-900/5">
        <div className="font-bold text-lg">অ্যাডমিন প্যানেল</div>
        <Sheet>
          <SheetTrigger asChild>
            <Button variant="ghost" size="icon"><Menu /></Button>
          </SheetTrigger>
          <SheetContent>
            <SheetHeader>
              <SheetTitle>মেনু</SheetTitle>
            </SheetHeader>
            <div className="flex flex-col gap-4 mt-8">
              <Button onClick={() => setShowAddMember(true)} variant="outline" className="justify-start">
                <UserPlus className="mr-2 h-4 w-4" /> নতুন সদস্য
              </Button>
              <Button onClick={() => setShowAddContribution(true)} variant="outline" className="justify-start">
                <CreditCard className="mr-2 h-4 w-4" /> চাঁদা যোগ
              </Button>
              <Button onClick={() => setShowCreatePoll(true)} variant="outline" className="justify-start">
                <BarChart2 className="mr-2 h-4 w-4" /> নতুন পোল
              </Button>
              <Button onClick={handleLogout} variant="destructive" className="justify-start">
                <LogOut className="mr-2 h-4 w-4" /> লগআউট
              </Button>
            </div>
          </SheetContent>
        </Sheet>
      </div>

      <div className="max-w-7xl mx-auto p-4 md:p-8 space-y-8">
        {/* Desktop Header */}
        <div className="hidden md:flex justify-between items-center glass p-6 rounded-[1.75rem]">
          <div>
            <h1 className="text-3xl font-extrabold tracking-tight text-gradient">অ্যাডমিন ড্যাশবোর্ড</h1>
            <p className="text-gray-500">সংগঠনের সকল কার্যক্রম নিয়ন্ত্রণ করুন</p>
          </div>
          <div className="flex gap-4">
            <Button onClick={() => setShowAddMember(true)} className="shadow-lg shadow-emerald-600/25">
              <UserPlus className="mr-2 h-4 w-4" /> সদস্য যোগ
            </Button>
            <Button onClick={() => setShowAddContribution(true)} className="bg-gradient-to-r from-amber-500 to-amber-600 hover:from-amber-500 hover:to-amber-600 text-white shadow-lg shadow-amber-600/30 ring-1 ring-white/30 ring-inset hover:brightness-110">
              <CreditCard className="mr-2 h-4 w-4" /> চাঁদা যোগ
            </Button>
            <Button onClick={() => setShowCreatePoll(true)} variant="outline" className="border-purple-200 text-purple-700 hover:bg-purple-50">
              <BarChart2 className="mr-2 h-4 w-4" /> নতুন পোল
            </Button>
            <Button onClick={handleLogout} variant="destructive">
              <LogOut className="mr-2 h-4 w-4" /> লগআউট
            </Button>
          </div>
        </div>

        {error && (
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" />
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <Card className="overflow-hidden border-none hover:shadow-2xl hover:-translate-y-0.5 transition-all duration-300 bg-gradient-to-br from-sky-600 via-blue-700 to-indigo-800 text-white ring-1 ring-white/30 ring-inset shadow-xl shadow-blue-600/25">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-semibold text-white [text-shadow:0_1px_4px_rgba(0,0,0,0.35)]">মোট সদস্য</CardTitle>
              <Users className="h-9 w-9 rounded-xl bg-white/20 p-2 text-white ring-1 ring-white/30" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-extrabold tracking-tight text-white drop-shadow-[0_2px_6px_rgba(0,0,0,0.35)]">{toBengaliNumber(members.length)}</div>
            </CardContent>
          </Card>
          <Card className="overflow-hidden border-none hover:shadow-2xl hover:-translate-y-0.5 transition-all duration-300 bg-gradient-to-br from-emerald-600 via-emerald-700 to-teal-800 text-white ring-1 ring-white/30 ring-inset shadow-xl shadow-emerald-600/25">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-semibold text-white [text-shadow:0_1px_4px_rgba(0,0,0,0.35)]">মোট তহবিল</CardTitle>
              <Wallet className="h-9 w-9 rounded-xl bg-white/20 p-2 text-white ring-1 ring-white/30" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-extrabold tracking-tight text-white drop-shadow-[0_2px_6px_rgba(0,0,0,0.35)]">৳{toBengaliNumber(getTotalFund().toFixed(2))}</div>
            </CardContent>
          </Card>
          <Card className="overflow-hidden border-none hover:shadow-2xl hover:-translate-y-0.5 transition-all duration-300 bg-gradient-to-br from-violet-600 via-purple-700 to-fuchsia-800 text-white ring-1 ring-white/30 ring-inset shadow-xl shadow-purple-600/25">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-semibold text-white [text-shadow:0_1px_4px_rgba(0,0,0,0.35)]">জমা (চলতি মাস)</CardTitle>
              <TrendingUp className="h-9 w-9 rounded-xl bg-white/20 p-2 text-white ring-1 ring-white/30" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-extrabold tracking-tight text-white drop-shadow-[0_2px_6px_rgba(0,0,0,0.35)]">৳{toBengaliNumber(getPaymentStats().totalAmount)}</div>
            </CardContent>
          </Card>
           <Card className="overflow-hidden border-none hover:shadow-2xl hover:-translate-y-0.5 transition-all duration-300 bg-gradient-to-br from-rose-500 via-rose-600 to-red-700 text-white ring-1 ring-white/30 ring-inset shadow-xl shadow-rose-600/25">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-semibold text-white [text-shadow:0_1px_4px_rgba(0,0,0,0.35)]">বকেয়া সদস্য</CardTitle>
              <AlertCircle className="h-9 w-9 rounded-xl bg-white/20 p-2 text-white ring-1 ring-white/30" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-extrabold tracking-tight text-white drop-shadow-[0_2px_6px_rgba(0,0,0,0.35)]">{toBengaliNumber(getPaymentStats().unpaidMembers)}</div>
            </CardContent>
          </Card>
        </div>

        <Tabs defaultValue="members" className="space-y-4">
          <TabsList className="grid w-full grid-cols-2 md:grid-cols-4 lg:grid-cols-8 gap-3 mb-8 h-auto bg-transparent">
            <TabsTrigger value="members" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-blue-100 rounded-full"><Users className="h-5 w-5 text-blue-600" /></div>
              <span className="text-xs font-medium">সদস্য</span>
            </TabsTrigger>
            <TabsTrigger value="payments" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-green-100 rounded-full"><CreditCard className="h-5 w-5 text-green-600" /></div>
              <span className="text-xs font-medium">হিসাব</span>
            </TabsTrigger>
            <TabsTrigger value="overview" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-purple-100 rounded-full"><BarChart2 className="h-5 w-5 text-purple-600" /></div>
              <span className="text-xs font-medium">সারসংক্ষেপ</span>
            </TabsTrigger>
            <TabsTrigger value="polls" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-pink-100 rounded-full"><FileText className="h-5 w-5 text-pink-600" /></div>
              <span className="text-xs font-medium">পোলস</span>
            </TabsTrigger>
            <TabsTrigger value="financials" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-indigo-100 rounded-full"><TrendingUp className="h-5 w-5 text-indigo-600" /></div>
              <span className="text-xs font-medium">অর্থ</span>
            </TabsTrigger>
            <TabsTrigger value="loans" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-amber-100 rounded-full"><Wallet className="h-5 w-5 text-amber-600" /></div>
              <span className="text-xs font-medium">লোন</span>
            </TabsTrigger>
            <TabsTrigger value="investments" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-teal-100 rounded-full"><Briefcase className="h-5 w-5 text-teal-600" /></div>
              <span className="text-xs font-medium">বিনিয়োগ</span>
            </TabsTrigger>
            <TabsTrigger value="agreement" className="flex flex-col items-center justify-center gap-2 p-3 h-auto min-h-[5.5rem] bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl data-[state=active]:bg-gradient-to-br data-[state=active]:from-emerald-500 data-[state=active]:to-teal-700 data-[state=active]:text-white data-[state=active]:shadow-xl data-[state=active]:shadow-emerald-600/30 border border-white/20 transition-all">
              <div className="p-2 bg-amber-100 rounded-full"><ScrollText className="h-5 w-5 text-amber-600" /></div>
              <span className="text-xs font-medium">চুক্তিপত্র</span>
            </TabsTrigger>
          </TabsList>

          <TabsContent value="members" className="space-y-4">
             <div className="flex items-center gap-2 mb-4">
                <Search className="text-muted-foreground w-4 h-4" />
                <Input
                   placeholder="নাম বা একাউন্ট নম্বর দিয়ে খুঁজুন..."
                   value={searchQuery}
                   onChange={(e) => setSearchQuery(e.target.value)}
                   className="max-w-sm"
                />
             </div>

            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
              <AnimatePresence>
                {filteredMembers.map((member) => (
                  <motion.div
                    key={member.id}
                    initial={{ opacity: 0, scale: 0.95 }}
                    animate={{ opacity: 1, scale: 1 }}
                    exit={{ opacity: 0, scale: 0.95 }}
                    transition={{ duration: 0.2 }}
                  >
                    <Card className="hover:shadow-2xl hover:shadow-emerald-900/10 hover:-translate-y-0.5 transition-all duration-300 hover:border-emerald-300/70">
                      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                        <div className="flex items-center gap-3">
                           <Avatar className="h-10 w-10">
                              <AvatarImage src={member.profileImage} alt={member.name} />
                              <AvatarFallback>{member.name.charAt(0)}</AvatarFallback>
                           </Avatar>
                           <div>
                              <CardTitle className="text-sm font-medium">
                                 {member.name}
                              </CardTitle>
                              <Badge variant="outline">{toBengaliNumber(member.accountNumber)}</Badge>
                           </div>
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-xs text-muted-foreground mt-2 space-y-1">
                          <p>{toBengaliNumber(member.phone || "ফোন নম্বর নেই")}</p>
                          <p>যোগদান: {new Date(member.createdAt).toLocaleDateString('bn-BD')}</p>
                          <div className="pt-2 flex justify-between items-center">
                             <span className="font-bold text-primary">
                                ৳{toBengaliNumber(member.contributions.reduce((s, c) => s + c.amount, 0))}
                             </span>
                             <div className="flex gap-1">
                                <Button
                                    variant="ghost"
                                    size="sm"
                                    className="h-8 w-8 p-0"
                                    onClick={() => setSelectedMember(member)}
                                >
                                    <Eye className="h-4 w-4" />
                                </Button>
                                <Button
                                    variant="ghost"
                                    size="sm"
                                    className="h-8 w-8 p-0"
                                    onClick={() => generateMemberPDF(member)}
                                    disabled={generatingPDF === member.id}
                                >
                                    <FileText className="h-4 w-4" />
                                </Button>
                             </div>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </motion.div>
                ))}
              </AnimatePresence>
            </div>
          </TabsContent>

          <TabsContent value="payments">
            <Card>
              <CardHeader>
                <CardTitle>পেমেন্ট ম্যাট্রিক্স</CardTitle>
                <p className="text-xs text-muted-foreground">ফাঁকা ঘরে চাপ দিলে ওই মাসের চাঁদা সরাসরি জমা দেওয়া যাবে</p>
                <div className="flex flex-wrap gap-2 mt-2">
                   <Select value={selectedYear.toString()} onValueChange={(v) => setSelectedYear(parseInt(v))}>
                      <SelectTrigger className="w-[100px]">
                         <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                         {[2023, 2024, 2025, 2026].map(y => <SelectItem key={y} value={y.toString()}>{toBengaliNumber(y)}</SelectItem>)}
                      </SelectContent>
                   </Select>
                   <Select value={selectedMonth} onValueChange={setSelectedMonth}>
                      <SelectTrigger className="w-[120px]">
                         <SelectValue placeholder="মাস" />
                      </SelectTrigger>
                      <SelectContent>
                         <SelectItem value="all">সব মাস</SelectItem>
                         {Object.entries({
                            "01": "জানুয়ারি", "02": "ফেব্রুয়ারি", "03": "মার্চ", "04": "এপ্রিল",
                            "05": "মে", "06": "জুন", "07": "জুলাই", "08": "আগস্ট",
                            "09": "সেপ্টেম্বর", "10": "অক্টোবর", "11": "নভেম্বর", "12": "ডিসেম্বর"
                         }).map(([k, v]) => <SelectItem key={k} value={k}>{v}</SelectItem>)}
                     </SelectContent>
                  </Select>
               </div>
              </CardHeader>
              <CardContent className="overflow-auto">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead className="w-[200px]">সদস্য</TableHead>
                      {getFilteredMonths().map(m => (
                        <TableHead key={m.key} className="text-center min-w-[80px]">{m.monthName}</TableHead>
                      ))}
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {members.map(member => (
                      <TableRow key={member.id}>
                        <TableCell className="font-medium">
                           <div className="flex items-center gap-2">
                              <Avatar className="h-8 w-8">
                                 <AvatarImage src={member.profileImage} alt={member.name} />
                                 <AvatarFallback className="text-xs">{member.name.charAt(0)}</AvatarFallback>
                              </Avatar>
                              <div>
                                 <div className="text-sm">{member.name}</div>
                                 <div className="text-xs text-muted-foreground">{toBengaliNumber(member.accountNumber)}</div>
                              </div>
                           </div>
                        </TableCell>
                        {getFilteredMonths().map(m => {
                          const paid = member.contributions.find(c => c.month === m.month && c.year === m.year)
                          return (
                            <TableCell key={m.key} className="text-center p-1.5">
                              {paid ? (
                                <button
                                  type="button"
                                  onClick={() => openMatrixCell(member, m, paid)}
                                  aria-label={`${member.name} ${m.monthName} ${m.year} জমা ৳${paid.amount}`}
                                  className="min-h-[44px] w-full rounded-xl bg-emerald-100 px-1 py-2 text-xs font-bold text-emerald-800 ring-1 ring-emerald-200 transition hover:bg-emerald-200 active:scale-95 dark:bg-emerald-500/20 dark:text-emerald-200 dark:ring-emerald-400/30"
                                >
                                  ৳{toBengaliNumber(paid.amount)}
                                </button>
                              ) : (
                                <button
                                  type="button"
                                  onClick={() => openMatrixCell(member, m)}
                                  aria-label={`${member.name} ${m.monthName} ${m.year} চাঁদা যোগ করুন`}
                                  className="min-h-[44px] w-full rounded-xl border border-dashed border-rose-300 bg-rose-50 px-1 py-2 text-xs font-semibold text-rose-500 transition hover:border-emerald-400 hover:bg-emerald-50 hover:text-emerald-700 active:scale-95 dark:border-rose-400/40 dark:bg-rose-500/10 dark:text-rose-300 dark:hover:bg-emerald-500/15 dark:hover:text-emerald-200"
                                >
                                  + যোগ
                                </button>
                              )}
                            </TableCell>
                          )
                        })}
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="overview">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <Card className="h-[400px] flex flex-col">
                <CardHeader>
                  <CardTitle>মাসিক আয় (সর্বশেষ ৬ মাস)</CardTitle>
                </CardHeader>
                <CardContent className="flex-1 min-h-0">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={getMonthlyData()}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="name" fontSize={12} tickMargin={10} />
                      <YAxis />
                      <Tooltip />
                      <Legend />
                      <Bar dataKey="total" name="মোট টাকা" fill="#16a34a" radius={[4, 4, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </CardContent>
              </Card>

              <Card className="h-[400px] flex flex-col">
                <CardHeader>
                  <CardTitle>চলতি মাসের পেমেন্ট স্ট্যাটাস</CardTitle>
                </CardHeader>
                <CardContent className="flex-1 min-h-0">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={getCurrentMonthPaymentData()}
                        cx="50%"
                        cy="50%"
                        innerRadius={60}
                        outerRadius={80}
                        fill="#8884d8"
                        paddingAngle={5}
                        dataKey="value"
                        label
                      >
                        {getCurrentMonthPaymentData().map((entry, index) => (
                          <Cell key={`cell-${index}`} fill={PIE_COLORS[index % PIE_COLORS.length]} />
                        ))}
                      </Pie>
                      <Tooltip />
                      <Legend />
                    </PieChart>
                  </ResponsiveContainer>
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          <TabsContent value="polls" className="space-y-4">
            <div className="grid gap-4 md:grid-cols-2">
              {polls.map((poll) => (
                <Card key={poll.id} className={!poll.isActive ? "opacity-75" : ""}>
                  <CardHeader>
                    <div className="flex justify-between items-start">
                      <div className="space-y-1">
                        <CardTitle className="text-base">{poll.question}</CardTitle>
                        <CardDescription>{new Date(poll.createdAt).toLocaleDateString('bn-BD')}</CardDescription>
                      </div>
                      <Badge variant={poll.isActive ? "default" : "secondary"}>
                        {poll.isActive ? "চলমান" : "বন্ধ"}
                      </Badge>
                    </div>
                  </CardHeader>
                  <CardContent className="space-y-4">
                    <div className="space-y-2">
                      {poll.options.map((option) => {
                         const totalVotes = poll._count.votes || 0
                         const percentage = totalVotes > 0 ? Math.round((option._count.votes / totalVotes) * 100) : 0

                         return (
                          <div key={option.id} className="space-y-1">
                            <div className="flex justify-between text-sm">
                              <span>{option.text}</span>
                              <span className="text-muted-foreground">{percentage}% ({option._count.votes})</span>
                            </div>
                            <Progress value={percentage} className="h-2" />
                          </div>
                         )
                      })}
                    </div>
                    <div className="flex justify-between items-center text-sm text-muted-foreground pt-2 border-t">
                      <span>মোট ভোট: {poll._count.votes}</span>
                      {poll.isActive && (
                        <Button
                          variant="destructive"
                          size="sm"
                          onClick={() => handleEndPoll(poll.id)}
                        >
                          পোল বন্ধ করুন
                        </Button>
                      )}
                    </div>
                  </CardContent>
                </Card>
              ))}
              {polls.length === 0 && (
                <div className="col-span-2 text-center py-10 text-muted-foreground">
                  কোন পোল নেই
                </div>
              )}
            </div>
          </TabsContent>

          <TabsContent value="financials">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <Card>
                <CardHeader>
                  <CardTitle>আর্থিক ব্যবস্থাপনা</CardTitle>
                  <CardDescription>সকল সদস্যের জন্য চার্জ বা মুনাফা যোগ করুন</CardDescription>
                </CardHeader>
                <CardContent>
                  <form onSubmit={handleFinancialAdjustment} className="space-y-4">
                      <div className="space-y-2">
                          <Label>ধরন</Label>
                          <Select onValueChange={v => setAdjustment({...adjustment, type: v})}>
                              <SelectTrigger><SelectValue placeholder="নির্বাচন করুন" /></SelectTrigger>
                              <SelectContent>
                                  <SelectItem value="CHARGE">ব্যাংক চার্জ (কর্তন)</SelectItem>
                                  <SelectItem value="INTEREST">ব্যাংক মুনাফা (যোগ)</SelectItem>
                              </SelectContent>
                          </Select>
                      </div>
                      <div className="space-y-2">
                          <Label htmlFor="adj-amount">পরিমাণ (টাকা)</Label>
                          <Input id="adj-amount" type="number" step="0.01" min="0" value={adjustment.amount} onChange={e => setAdjustment({...adjustment, amount: e.target.value})} placeholder="0.00" />
                      </div>
                      <div className="space-y-2">
                          <Label htmlFor="adj-desc">বিবরণ</Label>
                          <Input id="adj-desc" value={adjustment.description} onChange={e => setAdjustment({...adjustment, description: e.target.value})} placeholder="যেমন: বাৎসরিক চার্জ" />
                      </div>
                      <div className="space-y-2">
                          <Label>কাদের জন্য?</Label>
                          <Select onValueChange={v => setAdjustment({...adjustment, target: v})} defaultValue="all">
                              <SelectTrigger><SelectValue placeholder="নির্বাচন করুন" /></SelectTrigger>
                              <SelectContent>
                                  <SelectItem value="all">সকল সদস্য</SelectItem>
                                  <SelectItem value="specific">নির্দিষ্ট সদস্য</SelectItem>
                              </SelectContent>
                          </Select>
                      </div>

                      {adjustment.target === 'specific' && (
                        <div className="space-y-2">
                          <Label>সদস্য নির্বাচন করুন</Label>
                          <Select onValueChange={v => setAdjustment({...adjustment, memberId: v})}>
                            <SelectTrigger><SelectValue placeholder="সদস্য নির্বাচন করুন" /></SelectTrigger>
                            <SelectContent>
                              {members.map(m => (
                                <SelectItem key={m.id} value={m.id}>
                                  {m.name} ({toBengaliNumber(m.accountNumber)})
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                        </div>
                      )}

                      <Button type="submit" disabled={loading}>সাবমিট করুন</Button>
                  </form>
                </CardContent>
              </Card>

              <Card>
                  <CardHeader>
                      <CardTitle>গ্লোবাল লেনদেন ইতিহাস</CardTitle>
                      <CardDescription>সকল ফাণ্ড অ্যাডজাস্টমেন্ট</CardDescription>
                  </CardHeader>
                  <CardContent className="h-[400px] overflow-auto">
                      <Table>
                          <TableHeader>
                              <TableRow>
                                  <TableHead>তারিখ</TableHead>
                                  <TableHead>ধরন</TableHead>
                                  <TableHead>পরিমাণ</TableHead>
                              </TableRow>
                          </TableHeader>
                          <TableBody>
                              {fundAdjustments.map((adj) => (
                                  <TableRow key={adj.id}>
                                      <TableCell>{new Date(adj.date).toLocaleDateString('bn-BD')}</TableCell>
                                      <TableCell>
                                          <Badge variant={adj.type === 'INTEREST' ? 'default' : 'destructive'}>
                                              {adj.type === 'INTEREST' ? 'মুনাফা' : 'চার্জ'}
                                          </Badge>
                                      </TableCell>
                                      <TableCell>৳{toBengaliNumber(adj.amount)}</TableCell>
                                  </TableRow>
                              ))}
                              {fundAdjustments.length === 0 && (
                                  <TableRow>
                                      <TableCell colSpan={3} className="text-center text-muted-foreground">কোন লেনদেন নেই</TableCell>
                                  </TableRow>
                              )}
                          </TableBody>
                      </Table>
                  </CardContent>
              </Card>
            </div>
          </TabsContent>

          <TabsContent value="loans" className="space-y-4">
            <Card>
              <CardHeader>
                <CardTitle>লোন ম্যানেজমেন্ট</CardTitle>
                <CardDescription>সদস্যদের লোনের আবেদন এবং বর্তমান অবস্থা</CardDescription>
              </CardHeader>
              <CardContent>
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>সদস্য</TableHead>
                      <TableHead>পরিমাণ</TableHead>
                      <TableHead>কারণ</TableHead>
                      <TableHead>তারিখ</TableHead>
                      <TableHead>স্ট্যাটাস</TableHead>
                      <TableHead className="text-right">অ্যাকশন</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {adminLoans.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={6} className="text-center">কোনো লোন নেই</TableCell>
                      </TableRow>
                    ) : (
                      adminLoans.map((loan) => (
                        <TableRow key={loan.id}>
                          <TableCell className="font-medium">
                            {loan.member?.name} <br/>
                            <span className="text-xs text-muted-foreground">{loan.member?.accountNumber}</span>
                          </TableCell>
                          <TableCell>৳{loan.amount}</TableCell>
                          <TableCell>{loan.purpose}</TableCell>
                          <TableCell>{new Date(loan.createdAt).toLocaleDateString('bn-BD')}</TableCell>
                          <TableCell>
                            <Badge variant={loan.status === 'APPROVED' ? 'default' : loan.status === 'REJECTED' ? 'destructive' : loan.status === 'PAID' ? 'secondary' : 'outline'}>
                              {loan.status}
                            </Badge>
                          </TableCell>
                          <TableCell className="text-right space-x-2">
                            {loan.status === 'PENDING' && (
                              <>
                                <Button size="sm" variant="default" className="bg-gradient-to-r from-amber-500 to-amber-600 hover:from-amber-500 hover:to-amber-600 text-white shadow-lg shadow-amber-600/30 ring-1 ring-white/30 ring-inset hover:brightness-110" onClick={() => handleUpdateLoanStatus(loan.id, 'APPROVED')}>অনুমোদন</Button>
                                <Button size="sm" variant="destructive" onClick={() => handleUpdateLoanStatus(loan.id, 'REJECTED')}>বাতিল</Button>
                              </>
                            )}
                            {loan.status === 'APPROVED' && (
                              <Button size="sm" variant="outline" onClick={() => handleUpdateLoanStatus(loan.id, 'PAID')}>পরিশোধিত</Button>
                            )}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="investments" className="space-y-4">
            <div className="flex justify-between items-center">
              <h2 className="text-xl font-bold">ফান্ড বিনিয়োগ</h2>
              <Dialog open={showAddInvestment} onOpenChange={setShowAddInvestment}>
                <DialogTrigger asChild>
                  <Button className="bg-teal-600 hover:bg-teal-700">নতুন বিনিয়োগ</Button>
                </DialogTrigger>
                <DialogContent>
                  <DialogHeader>
                    <DialogTitle>নতুন ফান্ড বিনিয়োগ</DialogTitle>
                  </DialogHeader>
                  <form onSubmit={handleAddInvestment} className="space-y-4">
                    <div className="space-y-2">
                      <Label>পরিমাণ (টাকা)</Label>
                      <Input
                        type="number"
                        value={newInvestment.amount}
                        onChange={(e) => setNewInvestment({ ...newInvestment, amount: e.target.value })}
                        required
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>প্রজেক্ট / খাত</Label>
                      <Input
                        value={newInvestment.project}
                        onChange={(e) => setNewInvestment({ ...newInvestment, project: e.target.value })}
                        required
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>বিবরণ</Label>
                      <Textarea
                        value={newInvestment.description}
                        onChange={(e) => setNewInvestment({ ...newInvestment, description: e.target.value })}
                      />
                    </div>
                    <Button type="submit" className="w-full bg-teal-600 hover:bg-teal-700">সংরক্ষণ করুন</Button>
                  </form>
                </DialogContent>
              </Dialog>
            </div>

            <Card>
              <CardContent className="p-0">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>প্রজেক্ট</TableHead>
                      <TableHead>পরিমাণ</TableHead>
                      <TableHead>তারিখ</TableHead>
                      <TableHead>স্ট্যাটাস</TableHead>
                      <TableHead className="text-right">অ্যাকশন</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {investments.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={5} className="text-center py-6 text-muted-foreground">কোনো বিনিয়োগ নেই</TableCell>
                      </TableRow>
                    ) : (
                      investments.map((inv) => (
                        <TableRow key={inv.id}>
                          <TableCell className="font-medium">
                            {inv.project}
                            {inv.description && <div className="text-xs text-muted-foreground mt-1">{inv.description.startsWith("AGREEMENT_V1:") ? "বিনিয়োগ চুক্তিপত্রের রেকর্ড — চুক্তিপত্র ট্যাবে দেখুন" : inv.description}</div>}
                          </TableCell>
                          <TableCell>৳{inv.amount}</TableCell>
                          <TableCell>{new Date(inv.date).toLocaleDateString('bn-BD')}</TableCell>
                          <TableCell>
                            <Badge variant={inv.status === 'ACTIVE' ? 'default' : 'secondary'} className={inv.status === 'ACTIVE' ? 'bg-teal-500' : ''}>
                              {inv.status === 'ACTIVE' ? 'চলমান' : inv.status === 'AGREEMENT' ? 'চুক্তি সংরক্ষিত' : 'ফেরত'}
                            </Badge>
                          </TableCell>
                          <TableCell className="text-right">
                            {inv.status === 'ACTIVE' && (
                              <Button size="sm" variant="outline" onClick={() => handleUpdateInvestmentStatus(inv.id, 'RETURNED')}>
                                ফেরত নিন
                              </Button>
                            )}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="agreement" className="space-y-4">
            <InvestmentAgreement investments={investments} onRefresh={fetchInvestments} />
          </TabsContent>
        </Tabs>
      </div>

      {/* Add Member Dialog */}
      <Dialog open={showAddMember} onOpenChange={setShowAddMember}>
        <DialogContent className="sm:max-w-[425px]">
          <DialogHeader>
            <DialogTitle>নতুন সদস্য যোগ করুন</DialogTitle>
            <DialogDescription>সদস্যের প্রয়োজনীয় তথ্য প্রদান করুন</DialogDescription>
          </DialogHeader>
          <form onSubmit={handleAddMember} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="name">নাম</Label>
              <Input id="name" value={newMember.name} onChange={e => setNewMember({...newMember, name: e.target.value})} required />
            </div>
            <div className="space-y-2">
              <Label htmlFor="phone">ফোন</Label>
              <Input id="phone" value={newMember.phone} onChange={e => setNewMember({...newMember, phone: e.target.value})} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="address">ঠিকানা</Label>
              <Textarea id="address" value={newMember.address} onChange={e => setNewMember({...newMember, address: e.target.value})} />
            </div>
            <DialogFooter>
              <Button type="submit">সংরক্ষণ করুন</Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>

      {/* Add Contribution Dialog */}
      <Dialog open={showAddContribution} onOpenChange={setShowAddContribution}>
        <DialogContent className="sm:max-w-[425px]">
          <DialogHeader>
            <DialogTitle>চাঁদা গ্রহণ</DialogTitle>
          </DialogHeader>
          <form onSubmit={handleAddContribution} className="space-y-4">
            <div className="space-y-2">
              <Label>সদস্য</Label>
              <Select onValueChange={v => setNewContribution({...newContribution, memberId: v})}>
                <SelectTrigger><SelectValue placeholder="সদস্য নির্বাচন করুন" /></SelectTrigger>
                <SelectContent>
                  {members.map(m => <SelectItem key={m.id} value={m.id}>{m.name} ({m.accountNumber})</SelectItem>)}
                </SelectContent>
              </Select>
            </div>
            <div className="grid grid-cols-2 gap-4">
               <div className="space-y-2">
                  <Label>মাস</Label>
                  <Select onValueChange={v => setNewContribution({...newContribution, month: v})}>
                     <SelectTrigger><SelectValue placeholder="মাস" /></SelectTrigger>
                     <SelectContent>
                        {Object.entries({
                            "01": "জানুয়ারি", "02": "ফেব্রুয়ারি", "03": "মার্চ", "04": "এপ্রিল",
                            "05": "মে", "06": "জুন", "07": "জুলাই", "08": "আগস্ট",
                            "09": "সেপ্টেম্বর", "10": "অক্টোবর", "11": "নভেম্বর", "12": "ডিসেম্বর"
                         }).map(([k, v]) => <SelectItem key={k} value={k}>{v}</SelectItem>)}
                     </SelectContent>
                  </Select>
               </div>
               <div className="space-y-2">
                  <Label>বছর</Label>
                  <Input type="number" value={newContribution.year} onChange={e => setNewContribution({...newContribution, year: parseInt(e.target.value)})} />
               </div>
            </div>
            <div className="space-y-2">
               <Label>পরিমাণ</Label>
               <Input type="number" value={newContribution.amount} onChange={e => setNewContribution({...newContribution, amount: e.target.value})} />
            </div>
            <DialogFooter>
              <Button type="submit">জমা দিন</Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>

      {/* Payment matrix cell dialog */}
      <Dialog open={!!matrixEdit} onOpenChange={(open) => { if (!open) setMatrixEdit(null) }}>
        <DialogContent className="sm:max-w-[425px]">
          <DialogHeader>
            <DialogTitle>
              {matrixEdit?.existingAmount !== null && matrixEdit ? "জমা করা চাঁদা" : "চাঁদা জমা দিন"}
            </DialogTitle>
            <DialogDescription>
              {matrixEdit && (
                <>
                  {matrixEdit.member.name} ({toBengaliNumber(matrixEdit.member.accountNumber)}) —{" "}
                  {matrixEdit.monthName} {toBengaliNumber(matrixEdit.year)}
                </>
              )}
            </DialogDescription>
          </DialogHeader>
          {matrixEdit?.existingAmount !== null && matrixEdit ? (
            <div className="space-y-4">
              <div className="rounded-2xl bg-emerald-50 px-4 py-3 text-center text-2xl font-extrabold text-emerald-700 ring-1 ring-emerald-200 dark:bg-emerald-500/15 dark:text-emerald-200 dark:ring-emerald-400/30">
                ৳{toBengaliNumber(matrixEdit.existingAmount)}
              </div>
              <p className="text-sm text-muted-foreground">
                এই মাসের চাঁদা ইতিমধ্যে জমা আছে। জমা করা পরিমাণ বদলানোর সুবিধা এখনো নেই, তাই এটি শুধু দেখা যাবে।
              </p>
              <DialogFooter>
                <Button type="button" variant="outline" onClick={() => setMatrixEdit(null)}>বন্ধ করুন</Button>
              </DialogFooter>
            </div>
          ) : (
            <form onSubmit={handleMatrixSave} className="space-y-4">
              <div className="space-y-2">
                <Label htmlFor="matrix-amount">পরিমাণ (টাকা)</Label>
                <Input
                  id="matrix-amount"
                  type="number"
                  inputMode="decimal"
                  min="1"
                  step="any"
                  autoFocus
                  value={matrixAmount}
                  onChange={(e) => setMatrixAmount(e.target.value)}
                  required
                />
                <p className="text-xs text-muted-foreground">সেভ করলে সদস্যকে SMS-এ জানানো হবে (মোবাইল নম্বর থাকলে)।</p>
              </div>
              {matrixError && (
                <Alert variant="destructive">
                  <AlertCircle className="h-4 w-4" />
                  <AlertDescription>{matrixError}</AlertDescription>
                </Alert>
              )}
              <DialogFooter className="gap-2">
                <Button type="button" variant="outline" onClick={() => setMatrixEdit(null)} disabled={matrixSaving}>
                  বাতিল
                </Button>
                <Button type="submit" disabled={matrixSaving}>
                  {matrixSaving ? "সেভ হচ্ছে..." : "জমা দিন"}
                </Button>
              </DialogFooter>
            </form>
          )}
        </DialogContent>
      </Dialog>

      {/* Create Poll Dialog */}
      <Dialog open={showCreatePoll} onOpenChange={setShowCreatePoll}>
        <DialogContent className="sm:max-w-[425px]">
          <DialogHeader>
            <DialogTitle>নতুন পোল তৈরি করুন</DialogTitle>
          </DialogHeader>
          <form onSubmit={handleCreatePoll} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="poll-question">প্রশ্ন</Label>
              <Input
                id="poll-question"
                value={newPoll.question}
                onChange={(e) => setNewPoll({...newPoll, question: e.target.value})}
                placeholder="পোলের প্রশ্ন..."
                required
              />
            </div>
            <div className="space-y-2">
              <Label>অপশনস</Label>
              {newPoll.options.map((opt, idx) => (
                <div key={idx} className="flex gap-2">
                  <Input
                    value={opt}
                    onChange={(e) => {
                      const newOptions = [...newPoll.options]
                      newOptions[idx] = e.target.value
                      setNewPoll({...newPoll, options: newOptions})
                    }}
                    placeholder={`অপশন ${idx + 1}`}
                    required
                  />
                  {newPoll.options.length > 2 && (
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      onClick={() => {
                        const newOptions = newPoll.options.filter((_, i) => i !== idx)
                        setNewPoll({...newPoll, options: newOptions})
                      }}
                    >
                      <span className="text-red-500">×</span>
                    </Button>
                  )}
                </div>
              ))}
              <Button
                type="button"
                variant="outline"
                size="sm"
                className="w-full"
                onClick={() => setNewPoll({...newPoll, options: [...newPoll.options, ""]})}
              >
                + অপশন যোগ করুন
              </Button>
            </div>
            <DialogFooter>
              <Button type="submit">তৈরি করুন</Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>

      {/* Member Details Dialog */}
      <Dialog open={!!selectedMember} onOpenChange={(open) => !open && setSelectedMember(null)}>
         <DialogContent className="sm:max-w-[500px] max-h-[85vh] overflow-y-auto">
            <DialogHeader>
               <DialogTitle>সদস্যের বিস্তারিত তথ্য</DialogTitle>
            </DialogHeader>
            {selectedMember && (
               <div className="space-y-6">
                  <div className="flex justify-center">
                     <div className="flex flex-col items-center gap-2">
                        <Avatar className="h-32 w-32 border-4 border-muted">
                           <AvatarImage src={selectedMember.profileImage} alt={selectedMember.name} />
                           <AvatarFallback className="text-4xl">{selectedMember.name.charAt(0)}</AvatarFallback>
                        </Avatar>
                        <div className="text-center">
                           <h3 className="text-xl font-bold">{selectedMember.name}</h3>
                           <Badge variant="secondary" className="mt-1">
                              AC: {toBengaliNumber(selectedMember.accountNumber)}
                           </Badge>
                        </div>
                     </div>
                  </div>

                  <div className="space-y-3 border-t pt-4">
                     <h4 className="font-semibold text-muted-foreground">ব্যক্তিগত তথ্য</h4>
                     <div className="grid grid-cols-2 gap-4 text-sm">
                        <div>
                           <span className="block text-muted-foreground text-xs">ফোন</span>
                           <span>{toBengaliNumber(selectedMember.phone || "তথ্য নেই")}</span>
                        </div>
                        <div>
                           <span className="block text-muted-foreground text-xs">ইমেইল</span>
                           <span>{selectedMember.email || "তথ্য নেই"}</span>
                        </div>
                        <div>
                           <span className="block text-muted-foreground text-xs">জন্মতারিখ</span>
                           <span>{selectedMember.dob || "তথ্য নেই"}</span>
                        </div>
                        <div>
                           <span className="block text-muted-foreground text-xs">এনআইডি/জন্ম নিবন্ধন</span>
                           <span>{selectedMember.nid || "তথ্য নেই"}</span>
                        </div>
                        <div>
                           <span className="block text-muted-foreground text-xs">বাবার নাম</span>
                           <span>{selectedMember.fatherName || "তথ্য নেই"}</span>
                        </div>
                        <div>
                           <span className="block text-muted-foreground text-xs">মায়ের নাম</span>
                           <span>{selectedMember.motherName || "তথ্য নেই"}</span>
                        </div>
                        <div className="col-span-2">
                           <span className="block text-muted-foreground text-xs">ঠিকানা</span>
                           <span>{selectedMember.address || "তথ্য নেই"}</span>
                        </div>
                     </div>
                  </div>

                  <div className="space-y-3 border-t pt-4">
                     <h4 className="font-semibold text-muted-foreground">নমিনির তথ্য</h4>
                     <div className="flex items-start gap-4">
                        <Avatar className="h-16 w-16 border-2 border-muted">
                           <AvatarImage src={selectedMember.nomineeImage} alt="Nominee" />
                           <AvatarFallback>N</AvatarFallback>
                        </Avatar>
                        <div className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm flex-1">
                           <div>
                              <span className="block text-muted-foreground text-xs">নাম</span>
                              <span>{selectedMember.nomineeName || "তথ্য নেই"}</span>
                           </div>
                           <div>
                              <span className="block text-muted-foreground text-xs">সম্পর্ক</span>
                              <span>{selectedMember.nomineeRelation || "তথ্য নেই"}</span>
                           </div>
                           <div className="col-span-2">
                              <span className="block text-muted-foreground text-xs">এনআইডি/জন্ম নিবন্ধন</span>
                              <span>{selectedMember.nomineeNid || "তথ্য নেই"}</span>
                           </div>
                        </div>
                     </div>
                  </div>
               </div>
            )}
         </DialogContent>
      </Dialog>
    </div>
  )
}
