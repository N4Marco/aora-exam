import axios from 'axios'
import type { SchoolProfileResponse } from '@/features/school-profile/types/school-profile.types.ts'

export async function getSchoolProfile(
  schoolSlug: string,
  signal?: AbortSignal
) {
  const { data } = await axios.get<SchoolProfileResponse>(
    `/api/v1/schools/${encodeURIComponent(schoolSlug)}/profile`,
    { signal }
  )
  return data
}
