"use client"

import { useEffect, useState } from "react"
import { useParams, useRouter } from "next/navigation"
import { useAuth } from "@/contexts/AuthContext"
import { useTheme } from "@/contexts/ThemeContext"
import { DashboardNavigation } from "@/components/dashboard-navigation"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/components/ui/collapsible"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { medicalDocumentAPI, MedicalDocument } from "@/lib/api"
import { Button } from "@/components/ui/button"
import { Eye, Download, ChevronDown, ChevronRight } from "lucide-react"
import Link from "next/link"

export default function DoctorDocumentDetailsPage() {
  const params = useParams<{ employeeId: string }>() as any
  const documentId = Number(params?.employeeId)
  const { user, loading } = useAuth()
  const { themeColors } = useTheme()
  const router = useRouter()
  const [doc, setDoc] = useState<MedicalDocument | null>(null)
  const [fetching, setFetching] = useState(false)
  const [files, setFiles] = useState<string[]>([])
  const [filesLoading, setFilesLoading] = useState(false)
  const [openSections, setOpenSections] = useState<Record<string, boolean>>({
    identity: true,
    personalHistory: false,
    familyHistory: false,
    workHistory: false,
    workRecord: false,
    medicalExams: false,
    radiologicalExams: false,
    attachedFiles: false,
    medicalConclusions: false,
    doctorObservations: false,
  })
  const getThemeColor = (s: keyof typeof themeColors.colors.primary) => themeColors.colors.primary[s]

  const toggleSection = (section: string) => {
    setOpenSections(prev => ({ ...prev, [section]: !prev[section] }))
  }

  useEffect(() => {
    if (!loading && !user) {
      router.replace("/login")
    } else if (!loading && user && !user.roles.includes("MEDECIN_TRAVAIL")) {
      router.replace("/403")
  } else if (!loading && user && documentId) {
      load()
    }
  }, [user, loading, documentId])

  const load = async () => {
    setFetching(true)
    try {
  const res = await medicalDocumentAPI.getById(documentId)
  setDoc(res.data)
  // derive files from backend-provided metadata
  const names = (res.data?.additionalFiles || []).map((f: any) => f.fileName).filter(Boolean)
  setFiles(names)
    } catch (e) {
      setDoc(null)
    } finally {
      setFetching(false)
    }
  }

  const viewFile = async (fileName: string) => {
    try {
      const res = await medicalDocumentAPI.downloadFile(documentId, fileName)
      
      // Get the content type from response headers or guess from file extension
      let contentType = res.headers['content-type'] || 'application/octet-stream'
      
      // If no content type from server, try to determine from file extension
      if (contentType === 'application/octet-stream') {
        const ext = fileName.toLowerCase().split('.').pop()
        switch (ext) {
          case 'pdf':
            contentType = 'application/pdf'
            break
          case 'jpg':
          case 'jpeg':
            contentType = 'image/jpeg'
            break
          case 'png':
            contentType = 'image/png'
            break
          case 'gif':
            contentType = 'image/gif'
            break
          case 'txt':
            contentType = 'text/plain'
            break
          case 'docx':
            contentType = 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
            break
          case 'doc':
            contentType = 'application/msword'
            break
          default:
            contentType = 'application/octet-stream'
        }
      }
      
      const blob = new Blob([res.data], { type: contentType })
      const url = URL.createObjectURL(blob)
      window.open(url, "_blank")
      setTimeout(() => URL.revokeObjectURL(url), 60_000)
    } catch (e) {
      console.error('Error viewing file:', e)
      alert('Erreur lors de l\'ouverture du fichier')
    }
  }

  const downloadFile = async (fileName: string) => {
    try {
      const res = await medicalDocumentAPI.downloadFile(documentId, fileName)
      
      // Get the content type from response headers
      let contentType = res.headers['content-type'] || 'application/octet-stream'
      
      const blob = new Blob([res.data], { type: contentType })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = fileName
      document.body.appendChild(a)
      a.click()
      a.remove()
      setTimeout(() => URL.revokeObjectURL(url), 60_000)
    } catch (e) {
      console.error('Error downloading file:', e)
      alert('Erreur lors du téléchargement du fichier')
    }
  }

  if (loading || !user) return null

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 dark:from-slate-900 dark:via-slate-800 dark:to-slate-950">
      <DashboardNavigation userRole={user.roles[0]} currentPage="documents-medecin" />
      <div className="container mx-auto px-4 py-8 max-w-5xl">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-bold text-slate-900 dark:text-slate-100">Document médical #{documentId}</h1>
          <div className="flex gap-2">
            <Button variant="outline" onClick={load} disabled={fetching} className="border-slate-300 dark:border-slate-600">Actualiser</Button>
            <Link href={`/dashboard-medecin/documents/${documentId}/modifier`}>
              <Button className="text-white" style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}>Modifier</Button>
            </Link>
          </div>
        </div>

        <Card className="bg-white/90 dark:bg-slate-800/90 backdrop-blur-sm border-0 shadow-lg">
          <CardHeader>
            <CardTitle className="text-slate-900 dark:text-slate-100">Informations</CardTitle>
          </CardHeader>
          <CardContent>
            {fetching ? (
              <div className="py-10 text-center text-sm text-slate-500">Chargement...</div>
            ) : !doc ? (
              <div className="py-10 text-center text-sm text-slate-500">Aucun document trouvé</div>
            ) : (
              <div className="space-y-4">
                {/* Identité & emploi */}
                <Collapsible open={openSections.identity} onOpenChange={() => toggleSection('identity')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Identité & emploi</span>
                    {openSections.identity ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Nom complet</div>
                        <div className="font-medium">
                          {(doc.firstName || doc.lastName) ? `${doc.firstName || ''} ${doc.lastName || ''}`.trim() : '—'}
                        </div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Genre</div>
                        <div className="font-medium">{doc.gender || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Date de naissance</div>
                        <div className="font-medium">{doc.birthDate ? new Date(doc.birthDate).toLocaleDateString('fr-FR') : '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Lieu de naissance</div>
                        <div className="font-medium">{doc.birthLocation || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Poste</div>
                        <div className="font-medium">{doc.jobTitle || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Matricule</div>
                        <div className="font-medium">{doc.registrationNumber || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">CIN</div>
                        <div className="font-medium">{doc.identityNumber || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Téléphone</div>
                        <div className="font-medium">{doc.phone || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Entré à l'entreprise le</div>
                        <div className="font-medium">{doc.entryDateToCompany ? new Date(doc.entryDateToCompany).toLocaleDateString('fr-FR') : '—'}</div>
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Antecendents personnels */}
                <Collapsible open={openSections.personalHistory} onOpenChange={() => toggleSection('personalHistory')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antecendents personnels</span>
                    {openSections.personalHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-6">
                      {/* Medical History */}
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Affection congénitales</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.congenitalDisorders || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Maladies</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.diseases || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Interventions chirurgicales</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.surgicalInterventions || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Accidents du travail</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.workAccidents || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Autres accidents</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.otherAccidents || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Maladies professionnelles non indemnisables</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.nonCompensableOccupationalDiseases || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Maladies professionnelles indemnisables</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.compensableOccupationalDiseases || '—'}</div>
                        </div>
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="text-sm text-slate-500">Intoxications (hors professionnelles)</div>
                          <div className="font-medium whitespace-pre-wrap">{doc.poisoningOtherThanOccupationalPoisonings || '—'}</div>
                        </div>
                      </div>
                      
                      {/* Vaccinations */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Vaccinations</div>
                        {(doc.vaccinations && doc.vaccinations.length > 0) ? (
                          <div className="border rounded-lg overflow-hidden">
                            <Table>
                              <TableHeader>
                                <TableRow className="bg-slate-50 dark:bg-slate-800">
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Nom du vaccin</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Injections sérum</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date injections</TableHead>
                                </TableRow>
                              </TableHeader>
                              <TableBody>
                                {doc.vaccinations.map((vaccination: any, idx: number) => (
                                  <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                    <TableCell className="font-medium">{vaccination.name || '—'}</TableCell>
                                    <TableCell>{vaccination.date ? new Date(vaccination.date).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                    <TableCell>{vaccination.serumInjections || '—'}</TableCell>
                                    <TableCell>{vaccination.serumInjectionsDate ? new Date(vaccination.serumInjectionsDate).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                  </TableRow>
                                ))}
                              </TableBody>
                            </Table>
                          </div>
                        ) : (
                          <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                            <div className="text-sm">Aucune vaccination enregistrée</div>
                          </div>
                        )}
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Work History */}
                <Collapsible open={openSections.workHistory} onOpenChange={() => toggleSection('workHistory')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antécédents professionnels</span>
                    {openSections.workHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div>
                      {(doc.workHistory && doc.workHistory.length > 0) ? (
                        <div className="border rounded-lg overflow-hidden">
                          <Table>
                            <TableHeader>
                              <TableRow className="bg-slate-50 dark:bg-slate-800">
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Entreprise</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Poste</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date d'entrée</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date de sortie</TableHead>
                              </TableRow>
                            </TableHeader>
                            <TableBody>
                              {doc.workHistory.map((work: any, idx: number) => (
                                <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                  <TableCell className="font-medium">{work.companyName || '—'}</TableCell>
                                  <TableCell>{work.jobTitle || '—'}</TableCell>
                                  <TableCell>{work.entryDate ? new Date(work.entryDate).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                  <TableCell>{work.leavingDate ? new Date(work.leavingDate).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                </TableRow>
                              ))}
                            </TableBody>
                          </Table>
                        </div>
                      ) : (
                        <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                          <div className="text-sm">Aucune expérience professionnelle enregistrée</div>
                        </div>
                      )}
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                

                {/* Antecédents herditaires et familiaux */}
                <Collapsible open={openSections.familyHistory} onOpenChange={() => toggleSection('familyHistory')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antecédents herditaires et familiaux</span>
                    {openSections.familyHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Ascendants</div>
                        <div className="font-medium whitespace-pre-wrap">{doc.ascendantsHistory || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Conjoint</div>
                        <div className="font-medium whitespace-pre-wrap">{doc.spouseHistory || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Enfants</div>
                        <div className="font-medium whitespace-pre-wrap">{doc.childrenHistory || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Collatéraux</div>
                        <div className="font-medium whitespace-pre-wrap">{doc.collateralsHistory || '—'}</div>
                      </div>
                      <div className="md:col-span-2 p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Note sur les antécédents familiaux</div>
                        <div className="font-medium whitespace-pre-wrap">{doc.familyHistoryNote || '—'}</div>
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Examens medicaux */}
                <Collapsible open={openSections.medicalExams} onOpenChange={() => toggleSection('medicalExams')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Examens medicaux</span>
                    {openSections.medicalExams ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Médecin</div>
                        <div className="font-medium">{doc.doctor || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Date d'examen</div>
                        <div className="font-medium">{doc.medicalExaminationDate ? new Date(doc.medicalExaminationDate).toLocaleDateString('fr-FR') : '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Dents</div>
                        <div className="font-medium">{doc.teeth || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Téguments</div>
                        <div className="font-medium">{doc.integuments || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Taille (cm)</div>
                        <div className="font-medium">{doc.height || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Poids (kg)</div>
                        <div className="font-medium">{doc.weight || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Groupe sanguin</div>
                        <div className="font-medium">{doc.bloodType || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Rhésus</div>
                        <div className="font-medium">{doc.bloodSign || '—'}</div>
                      </div>
                      {/* Vision & audition */}
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Œil gauche (loin)</div>
                        <div className="font-medium">{doc.leftEyeFarVision || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Œil droit (loin)</div>
                        <div className="font-medium">{doc.rightEyeFarVision || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Œil gauche (près)</div>
                        <div className="font-medium">{doc.leftEyeNearVision || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Œil droit (près)</div>
                        <div className="font-medium">{doc.rightEyeNearVision || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Oreille gauche</div>
                        <div className="font-medium">{doc.leftEarHearing || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Oreille droite</div>
                        <div className="font-medium">{doc.rightEarHearing || '—'}</div>
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Examens radiologique */}
                <Collapsible open={openSections.radiologicalExams} onOpenChange={() => toggleSection('radiologicalExams')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Examens radiologique</span>
                    {openSections.radiologicalExams ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-6">
                      {/* Physical Examination */}
                      <div>
                        <div className="text-sm font-semibold text-slate-600 dark:text-slate-300 mb-3">Examen physique</div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Sujet présentant</div>
                            <div className="font-medium">{doc.subjectPresenting || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Appareil locomoteur</div>
                            <div className="font-medium">{doc.musculoskeletalSystem || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Respiratoire - Rhino</div>
                            <div className="font-medium">{doc.respiratorySystem?.rhino || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Respiratoire - Pharynx</div>
                            <div className="font-medium">{doc.respiratorySystem?.pharynx || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Respiratoire - Poumons</div>
                            <div className="font-medium">{doc.respiratorySystem?.lungs || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Respiratoire - Plèvre</div>
                            <div className="font-medium">{doc.respiratorySystem?.pleura || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Circulatoire - Cœur et vaisseaux</div>
                            <div className="font-medium">{doc.circulatorySystem?.heartAndVessels || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Circulatoire - Pouls</div>
                            <div className="font-medium">{doc.circulatorySystem?.pulse || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Circulatoire - Pression artérielle</div>
                            <div className="font-medium">{doc.circulatorySystem?.bloodPressure || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Circulatoire - Varices</div>
                            <div className="font-medium">{doc.circulatorySystem?.varicoseVeins || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Abdomen - Estomac</div>
                            <div className="font-medium">{doc.abdomenDetails?.stomach || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Abdomen - Intestins</div>
                            <div className="font-medium">{doc.abdomenDetails?.intestines || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Abdomen - Foie</div>
                            <div className="font-medium">{doc.abdomenDetails?.liver || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Abdomen - Parois</div>
                            <div className="font-medium">{doc.abdomenDetails?.walls || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Abdomen - Hernies</div>
                            <div className="font-medium">{doc.abdomenDetails?.hernias || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Abdomen - Ptosis</div>
                            <div className="font-medium">{doc.abdomenDetails?.ptosis || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Génito-urinaire - Urinaire</div>
                            <div className="font-medium">{doc.genitourinarySystemDetails?.urinary || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Génito-urinaire - Génital</div>
                            <div className="font-medium">{doc.genitourinarySystemDetails?.genital || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Génito-urinaire - Albumine</div>
                            <div className="font-medium">{doc.genitourinarySystemDetails?.albumin || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Génito-urinaire - Sucre</div>
                            <div className="font-medium">{doc.genitourinarySystemDetails?.sugar || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Génito-urinaire - Période</div>
                            <div className="font-medium">{doc.genitourinarySystemDetails?.period || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Rate</div>
                            <div className="font-medium">{doc.spleen || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Ganglions</div>
                            <div className="font-medium">{doc.lymphNodes || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Glandes endocrines</div>
                            <div className="font-medium">{doc.endocrinesGlands || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Neuro-psychime</div>
                            <div className="font-medium">{doc.neuropsyche || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Tremblement</div>
                            <div className="font-medium">{doc.tremor || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Équilibre</div>
                            <div className="font-medium">{doc.balance || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Tendons</div>
                            <div className="font-medium">{doc.tendons || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Oculaires</div>
                            <div className="font-medium">{doc.eyepieces || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Affections contagieuses</div>
                            <div className="font-medium">{doc.contagiousDiseases || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Réactions sérologiques</div>
                            <div className="font-medium">{doc.serologicalReactions || '—'}</div>
                          </div>
                        </div>
                      </div>

                      {/* Special Examinations */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Examens spéciaux</div>
                        {(doc.specialExaminations && doc.specialExaminations.length > 0) ? (
                          <div className="border rounded-lg overflow-hidden">
                            <Table>
                              <TableHeader>
                                <TableRow className="bg-slate-50 dark:bg-slate-800">
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Type d'examen</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Résultat</TableHead>
                                </TableRow>
                              </TableHeader>
                              <TableBody>
                                {doc.specialExaminations.map((exam: any, idx: number) => (
                                  <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                    <TableCell className="font-medium">{exam.type || '—'}</TableCell>
                                    <TableCell>{exam.date ? new Date(exam.date).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                    <TableCell>{exam.result || '—'}</TableCell>
                                  </TableRow>
                                ))}
                              </TableBody>
                            </Table>
                          </div>
                        ) : (
                          <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                            <div className="text-sm">Aucun examen spécial enregistré</div>
                          </div>
                        )}
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                 {/* Plan Médicale */}
                <Collapsible open={openSections.medicalPlan} onOpenChange={() => toggleSection('medicalPlan')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Plan Médicale</span>
                    {openSections.medicalPlan ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                        <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                          <div className="font-medium">{doc.subjectPresenting || '—'}</div>
                        </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Conclusion medicales */}
                <Collapsible open={openSections.medicalConclusions} onOpenChange={() => toggleSection('medicalConclusions')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Conclusion medicales</span>
                    {openSections.medicalConclusions ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                        <div className="text-sm text-slate-500">Aptitude au travail</div>
                        <div className="font-medium">{doc.workAbility || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40 md:col-span-2">
                        <div className="text-sm text-slate-500">Conclusions médicales</div>
                        <div className="font-medium whitespace-pre-wrap">{doc.medicalConclusions || '—'}</div>
                      </div>
                      <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                      <div className="text-sm text-slate-500">Observations du médecin</div>
                      <div className="font-medium whitespace-pre-wrap">{doc.doctorObservations || '—'}</div>
                    </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>




                {/* Fiche de poste */}
                <Collapsible open={openSections.workRecord} onOpenChange={() => toggleSection('workRecord')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Fiche de travail</span>
                    {openSections.workRecord ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-6">
                      
                      {/* Biométrie */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Biométrie</div>
                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Taille (cm)</div>
                            <div className="font-medium">{doc.workRecord?.biometry?.height || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Périmètre thoracique (cm)</div>
                            <div className="font-medium">{doc.workRecord?.biometry?.chestCircumference || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Poids (kg)</div>
                            <div className="font-medium">{doc.workRecord?.biometry?.weight || '—'}</div>
                          </div>
                        </div>
                      </div>

                      {/* Organes des sens */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Organes des sens</div>
                        <div className="space-y-4">
                          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Vision de près</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.vision?.near || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Vision de loin</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.vision?.far || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Vision des couleurs</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.vision?.colors || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Audition</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.hearing || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Équilibre</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.balance || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Station debout</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.abilityToStand || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Mouvements - Tronc</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.movementsTrunk || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Mouvements - Bassin</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.movementsPelvis || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Valeur musculaire - Tronc</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.muscularStrengthTrunk || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Valeur musculaire - Bassin</div>
                              <div className="font-medium">{doc.workRecord?.sensoryOrgans?.muscularStrengthPelvis || '—'}</div>
                            </div>
                          </div>
                        </div>
                      </div>

                      {/* Tolérance aux agents */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Tolérance aux agents</div>
                        <div className="grid grid-cols-1 gap-4">
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Mécaniques (Trépidation)</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.toleranceToAgents?.mechanical || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Physique (Intempérance)</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.toleranceToAgents?.physicalTolerance || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Physique (Tempérance)</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.toleranceToAgents?.physicalIntolerance || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Chimiques - Irritants téguments</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.toleranceToAgents?.chemicalSkinIrritants || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Chimiques - Irritants respiratoires</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.toleranceToAgents?.chemicalRespiratoryIrritants || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Chimiques - Agents toxiques</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.toleranceToAgents?.chemicalToxicAgents || '—'}</div>
                          </div>
                        </div>
                      </div>

                      {/* Conditions de travail */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Conditions de travail</div>
                        <div className="grid grid-cols-1 gap-4">
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Horaires de travail</div>
                            <div className="font-medium">{doc.workRecord?.workConditions?.workingHours || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Déplacements</div>
                            <div className="font-medium">{doc.workRecord?.workConditions?.travelRequirements || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Bilan générale</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.workConditions?.generalAssessment || '—'}</div>
                          </div>
                          <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="text-sm text-slate-500">Conclusion</div>
                            <div className="font-medium whitespace-pre-wrap">{doc.workRecord?.workConditions?.conclusion || '—'}</div>
                          </div>
                        </div>
                      </div>

                      {/* Psychotechnique */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Psychotechnique</div>
                        <div className="space-y-4">
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Coefficient de fatigue hors travail</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.fatigueOutsideWork || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Niveau scolaire</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.educationLevel || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Apprentissage</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.apprenticeship || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Certificat CAP</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.certificateCAP || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Goût du sujet</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.personalInterests || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Travail monotone</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.monotonousWorkTolerance || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Travail avec attention</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.attentionWork || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Travail sur machine</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.machineWork || '—'}</div>
                            </div>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Goût des responsabilités</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.responsibilityAcceptance || '—'}</div>
                            </div>
                            <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                              <div className="text-sm text-slate-500">Désir perfectionnement technique</div>
                              <div className="font-medium">{doc.workRecord?.psychotechnical?.technicalImprovementDesire || '—'}</div>
                            </div>
                          </div>
                          
                          {/* Examen psychotechnique */}
                          <div className="border-t border-slate-200 dark:border-slate-700 pt-4 mt-4">
                            <h4 className="text-sm font-medium text-slate-700 dark:text-slate-300 mb-3">Examen psychotechnique</h4>
                            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                              <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                                <div className="text-sm text-slate-500">Date</div>
                                <div className="font-medium">{doc.workRecord?.psychotechnical?.psychotechnicalExam?.date ? new Date(doc.workRecord.psychotechnical.psychotechnicalExam.date).toLocaleDateString('fr-FR') : '—'}</div>
                              </div>
                              <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                                <div className="text-sm text-slate-500">Lieu</div>
                                <div className="font-medium">{doc.workRecord?.psychotechnical?.psychotechnicalExam?.location || '—'}</div>
                              </div>
                              <div className="p-4 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                                <div className="text-sm text-slate-500">Numéro d'examen</div>
                                <div className="font-medium">{doc.workRecord?.psychotechnical?.psychotechnicalExam?.examNumber || '—'}</div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>

                      {/* Historique des postes */}
                      <div>
                        <div className="text-base font-semibold text-slate-700 dark:text-slate-300 mb-4">Historique des postes</div>
                        {(doc.workRecord?.jobHistory && doc.workRecord.jobHistory.length > 0) ? (
                          <div className="border rounded-lg overflow-hidden">
                            <Table>
                              <TableHeader>
                                <TableRow className="bg-slate-50 dark:bg-slate-800">
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date de début</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date de fin</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Poste</TableHead>
                                </TableRow>
                              </TableHeader>
                              <TableBody>
                                {doc.workRecord.jobHistory.map((job: any, idx: number) => (
                                  <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                    <TableCell className="font-medium">{job.startDate ? new Date(job.startDate).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                    <TableCell>{job.endDate ? new Date(job.endDate).toLocaleDateString('fr-FR') : '—'}</TableCell>
                                    <TableCell>{job.position || '—'}</TableCell>
                                  </TableRow>
                                ))}
                              </TableBody>
                            </Table>
                          </div>
                        ) : (
                          <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                            <div className="text-sm">Aucun poste enregistré</div>
                          </div>
                        )}
                      </div>

                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Fichiers joints */}
                <Collapsible open={openSections.attachedFiles} onOpenChange={() => toggleSection('attachedFiles')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Fichiers joints</span>
                    {openSections.attachedFiles ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    {filesLoading ? (
                      <div className="py-10 text-center text-sm text-slate-500">Chargement des fichiers...</div>
                    ) : files.length === 0 ? (
                      <div className="py-10 text-center text-sm text-slate-500">Aucun fichier</div>
                    ) : (
                      <div className="space-y-2">
                        {files.map((f) => (
                          <div key={f} className="flex items-center justify-between p-3 rounded-lg bg-slate-50 dark:bg-slate-700/40">
                            <div className="truncate text-slate-800 dark:text-slate-100" title={f}>{f}</div>
                            <div className="flex gap-2">
                              <Button size="sm" variant="outline" onClick={() => viewFile(f)} className="border-slate-300 dark:border-slate-600">
                                <Eye className="h-4 w-4 mr-1"/>Voir
                              </Button>
                              <Button size="sm" onClick={() => downloadFile(f)} className="text-white" style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}>
                                <Download className="h-4 w-4 mr-1"/>Télécharger
                              </Button>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </CollapsibleContent>
                </Collapsible>
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
