import { searchHospitals } from "@/lib/data";
import { NextRequest, NextResponse } from "next/server";

export async function GET(request: NextRequest) {
  try {
    const q = request.nextUrl.searchParams.get("q") || "";
    if (q.length < 1) return NextResponse.json([]);
    const results = searchHospitals(q, 30);
    return NextResponse.json(results);
  } catch (e) {
    console.error("Search error:", e);
    return NextResponse.json(
      { error: "搜索服务暂时不可用" },
      { status: 500 }
    );
  }
}
