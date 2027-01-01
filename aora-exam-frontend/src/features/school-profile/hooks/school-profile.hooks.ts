import { useQuery } from '@tanstack/react-query'
import { getSchoolProfile } from '@/features/school-profile/api/school-profile.api.ts'

const schoolProfileKeys = {
  detail: (schoolSlug: string) => ['school-profile', schoolSlug] as const
}

export function useSchoolProfile(schoolSlug: string) {
  return useQuery({
    queryKey: schoolProfileKeys.detail(schoolSlug),
    queryFn: ({ signal }) => getSchoolProfile(schoolSlug, signal)
  })
}
