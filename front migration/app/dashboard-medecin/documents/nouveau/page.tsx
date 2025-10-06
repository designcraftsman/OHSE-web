"use client"

import { useState, useEffect, useRef } from "react"
import { useRouter } from "next/navigation"
import { useAuth } from "@/contexts/AuthContext"
import { useTheme } from "@/contexts/ThemeContext"
import { DashboardNavigation } from "@/components/dashboard-navigation"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/components/ui/collapsible"
import { ChevronDown, ChevronRight, Plus, Trash2 } from "lucide-react"
import { EmployeeSelect } from "@/components/EmployeeSelect"
import { medicalDocumentAPI, CreateMedicalDocumentData } from "@/lib/api"

export default function NewMedicalDocumentPage() {
  // --- File upload logic copied from modify page ---
  const fileInputRef = useRef<HTMLInputElement>(null)
  const [dragActive, setDragActive] = useState(false)
  // (already declared above with modify page logic)
  const [uploading, setUploading] = useState(false)

  const handleFileSelect = async (files: FileList | null) => {
    if (!files) return
    const validFiles = Array.from(files).filter(file => {
      const validTypes = [
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'image/jpeg',
        'image/png',
        'image/gif'
      ]
      const maxSize = 10 * 1024 * 1024 // 10MB
      return validTypes.includes(file.type) && file.size <= maxSize
    })
    if (validFiles.length > 0) {
      setUploading(true)
      try {
        setSelectedFiles(prev => [...prev, ...validFiles])
      } finally {
        setUploading(false)
      }
    }
  }
  // Drag and drop handlers
  const handleDrag = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault()
    e.stopPropagation()
    if (e.type === 'dragenter' || e.type === 'dragover') setDragActive(true)
    else if (e.type === 'dragleave') setDragActive(false)
  }
  const handleDrop = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault()
    e.stopPropagation()
    setDragActive(false)
    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      handleFileSelect(e.dataTransfer.files)
    }
  }
  const handleBoxClick = () => {
    fileInputRef.current?.click()
  }
  const removeSelectedFile = (index: number) => {
    setSelectedFiles(prev => prev.filter((_, i) => i !== index))
  }
  const { user, loading } = useAuth()
  const { themeColors } = useTheme()
  const router = useRouter()

  const [employee, setEmployee] = useState<any>()
  const [saving, setSaving] = useState(false)
  const [form, setForm] = useState<CreateMedicalDocumentData>({
    id: 0,
    firstName: "",
    lastName: "",
    identityNumber: "",
    phone: "",
    familyHistoryNote: "",
    entryDateToCompany: "",
    gender: "",
    birthLocation: "",
    birthDate: "",
    jobTitle: "",
    registrationNumber: "",
    congenitalDisorders: "",
    diseases: "",
    surgicalInterventions: "",
    workAccidents: "",
    otherAccidents: "",
    nonCompensableOccupationalDiseases: "",
    compensableOccupationalDiseases: "",
    poisoningOtherThanOccupationalPoisonings: "",
    ascendantsHistory: "",
    spouseHistory: "",
    childrenHistory: "",
    collateralsHistory: "",
    medicalExaminationDate: "",
    doctor: "",
    teeth: "",
    integuments: "",
    height: "",
    weight: "",
    bloodType: "",
    bloodSign: "",
    leftEyeFarVision: "",
    rightEyeFarVision: "",
    leftEyeNearVision: "",
    rightEyeNearVision: "",
    leftEarHearing: "",
    rightEarHearing: "",
    workAbility: "",
    medicalConclusions: "",
    doctorObservations: "",
  musculoskeletalSystem: "",
  subjectPresenting: "",
  respiratorySystem: { rhino: "", pharynx: "", lungs: "", pleura: "" },
  circulatorySystem: { heartAndVessels: "", pulse: "", bloodPressure: "", varicoseVeins: "" },
  abdomenDetails: { stomach: "", intestines: "", liver: "", walls: "", hernias: "", ptosis: "" },
  genitourinarySystemDetails: { urinary: "", genital: "", albumin: "", sugar: "", period: "" },
  spleen: "",
  lymphNodes: "",
  endocrinesGlands: "",
  neuropsyche: "",
  tremor: "",
  balance: "",
  tendons: "",
  eyepieces: "",
  contagiousDiseases: "",
  serologicalReactions: "",
  specialExaminations: [],
  vaccinations: [],
  workHistory: [],
  workRecord: {
    biometry: {
      height: "",
      chestCircumference: "",
      weight: "",
      biometricCode: []
    },
    sensoryOrgans: {
      vision: { near: "", far: "", colors: "" },
      hearing: "",
      balance: "",
      abilityToStand: "",
      movementsTrunk: "",
      movementsPelvis: "",
      muscularStrengthTrunk: "",
      muscularStrengthPelvis: "",
      observationCode: []
    },
    toleranceToAgents: {
      mechanical: "",
      physicalTolerance: "",
      physicalIntolerance: "",
      chemicalSkinIrritants: "",
      chemicalRespiratoryIrritants: "",
      chemicalToxicAgents: ""
    },
    workConditions: {
      workingHours: "",
      travelRequirements: "",
      generalAssessment: "",
      conclusion: ""
    },
    psychotechnical: {
      fatigueOutsideWork: "",
      educationLevel: "",
      apprenticeship: "",
      certificateCAP: "",
      personalInterests: "",
      monotonousWorkTolerance: "",
      attentionWork: "",
      machineWork: "",
      responsibilityAcceptance: "",
      technicalImprovementDesire: "",
      psychotechnicalExam: {
        date: "",
        location: "",
        examNumber: ""
      }
    },
    jobHistory: []
  },
  })

  const [selectedFiles, setSelectedFiles] = useState<File[]>([])

  // State for collapsible sections
  const [openSections, setOpenSections] = useState({
    identity: true,
    personalHistory: false,
    workHistory: false,
    workRecord: false,
    familyHistory: false,
    medicalExams: false,
    radiologicalExams: false,
    medicalConclusions: false,
    doctorObservations: false,
    attachedFiles: false,
    medicalPlan: false
  })

  const toggleSection = (section: string) => {
    setOpenSections(prev => ({
      ...prev,
      [section]: !prev[section as keyof typeof prev]
    }))
  }

  // (already declared above with modify page logic)

  const removeFile = (index: number) => {
    setSelectedFiles(prev => prev.filter((_, i) => i !== index))
  }

  useEffect(() => {
    if (!loading && !user) router.replace("/login")
    else if (!loading && user && !user.roles.includes("MEDECIN_TRAVAIL")) router.replace("/403")
  }, [user, loading])

  const handleChange = (name: string, value: any) => {
    if (name.includes('.')) {
      const [parent, child] = name.split('.')
      setForm(prev => ({
        ...prev,
        [parent]: { ...(prev as any)[parent], [child]: value }
      }))
    } else {
      setForm(prev => ({ ...prev, [name]: value }))
    }
  }

  const handleSubmit = async () => {
    if (!employee) return
    setSaving(true)
    try {
      const payload: CreateMedicalDocumentData = { ...form, id: employee.id }
      const res = await medicalDocumentAPI.create(payload)
      
      // Upload files if any are selected
      if (selectedFiles.length > 0) {
        try {
          await medicalDocumentAPI.uploadFiles(res.data.id, selectedFiles)
        } catch (uploadError) {
          console.error('Error uploading files:', uploadError)
          // Continue anyway, document was created
        }
      }
      
      router.push(`/dashboard-medecin/documents/${employee.id}`)
    } catch (e) {
      // Optionally show toast
    } finally {
      setSaving(false)
    }
  }

  if (loading || !user) return null

  const getThemeColor = (s: keyof typeof themeColors.colors.primary) => themeColors.colors.primary[s]

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 dark:from-slate-900 dark:via-slate-800 dark:to-slate-950">
      <DashboardNavigation userRole={user.roles[0]} currentPage="documents-medecin" />
      <div className="container mx-auto px-4 py-8 max-w-5xl">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-bold text-slate-900 dark:text-slate-100">Nouveau document médical</h1>
          <Button
            onClick={handleSubmit}
            disabled={saving || !employee}
            className="text-white"
            style={{
              background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})`,
              boxShadow: `0 10px 25px -3px ${getThemeColor(500)}40, 0 4px 6px -2px ${getThemeColor(500)}20`
            }}
          >
            {saving ? (selectedFiles.length > 0 ? 'Enregistrement et téléchargement des fichiers...' : 'Enregistrement...') : 'Enregistrer'}
          </Button>
        </div>

        <Card className="bg-white/90 dark:bg-slate-800/90 backdrop-blur-sm border-0 shadow-lg">
          <CardHeader>
            <CardTitle className="text-slate-900 dark:text-slate-100">Nouveau document médical</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            {/* Identité & emploi */}
            <Collapsible open={openSections.identity} onOpenChange={() => toggleSection('identity')}>
              <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Identité & emploi</span>
                {openSections.identity ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
              </CollapsibleTrigger>
              <CollapsibleContent className="pt-4">
                <div className="space-y-4">
                  <div>
                    <Label>Salarié</Label>
                    <EmployeeSelect value={employee} onValueChange={setEmployee} />
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                      <Label>Prénom</Label>
                      <input 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.firstName || ''} 
                        onChange={e => handleChange('firstName', e.target.value)} 
                        placeholder="Prénom"
                      />
                    </div>
                    <div>
                      <Label>Nom</Label>
                      <input 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.lastName || ''} 
                        onChange={e => handleChange('lastName', e.target.value)} 
                        placeholder="Nom"
                      />
                    </div>
                    <div>
                      <Label>Genre</Label>
                      <Select value={form.gender || ''} onValueChange={v => handleChange('gender', v)}>
                        <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                          <SelectValue placeholder="Genre" />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="Male">Homme</SelectItem>
                          <SelectItem value="Female">Femme</SelectItem>
                          <SelectItem value="Other">Autre</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div>
                      <Label>Lieu de naissance</Label>
                      <input 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.birthLocation || ''} 
                        onChange={e => handleChange('birthLocation', e.target.value)} 
                        placeholder="Lieu de naissance"
                      />
                    </div>
                    <div>
                      <Label>Date de naissance</Label>
                      <input 
                        type="date"
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.birthDate || ''} 
                        onChange={e => handleChange('birthDate', e.target.value)} 
                      />
                    </div>
                    <div>
                      <Label>Titre du poste</Label>
                      <input 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.jobTitle || ''} 
                        onChange={e => handleChange('jobTitle', e.target.value)} 
                        placeholder="Titre du poste"
                      />
                    </div>
                    <div>
                      <Label>Matricule</Label>
                      <input 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.registrationNumber || ''} 
                        onChange={e => handleChange('registrationNumber', e.target.value)} 
                        placeholder="Matricule"
                      />
                    </div>
                    <div>
                      <Label>CIN</Label>
                      <input 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.identityNumber || ''} 
                        onChange={e => handleChange('identityNumber', e.target.value)} 
                        placeholder="CIN"
                      />
                    </div>
                    <div>
                      <Label>Téléphone</Label>
                      <input 
                        type="tel"
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.phone || ''} 
                        onChange={e => handleChange('phone', e.target.value)} 
                        placeholder="Téléphone"
                      />
                    </div>
                    <div>
                      <Label>Entré à l'entreprise le</Label>
                      <input 
                        type="date"
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                        value={form.entryDateToCompany || ''} 
                        onChange={e => handleChange('entryDateToCompany', e.target.value)} 
                      />
                    </div>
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
                  <div className="space-y-2">
                    <Label>Antécédents médicaux</Label>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <Label htmlFor="congenitalDisorders">Affection congénitales</Label>
                        <textarea 
                          id="congenitalDisorders" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.congenitalDisorders || ''} 
                          onChange={e => handleChange('congenitalDisorders', e.target.value)} 
                          placeholder="Décrivez les affections congénitales"
                        />
                      </div>
                      <div>
                        <Label htmlFor="diseases">Maladies</Label>
                        <textarea 
                          id="diseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.diseases || ''} 
                          onChange={e => handleChange('diseases', e.target.value)} 
                          placeholder="Décrivez les maladies"
                        />
                      </div>
                      <div>
                        <Label htmlFor="surgicalInterventions">Interventions chirurgicales</Label>
                        <textarea 
                          id="surgicalInterventions" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.surgicalInterventions || ''} 
                          onChange={e => handleChange('surgicalInterventions', e.target.value)} 
                          placeholder="Décrivez les interventions chirurgicales"
                        />
                      </div>
                      <div>
                        <Label htmlFor="workAccidents">Accidents du travail</Label>
                        <textarea 
                          id="workAccidents" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.workAccidents || ''} 
                          onChange={e => handleChange('workAccidents', e.target.value)} 
                          placeholder="Décrivez les accidents du travail"
                        />
                      </div>
                      <div>
                        <Label htmlFor="otherAccidents">Autres accidents</Label>
                        <textarea 
                          id="otherAccidents" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.otherAccidents || ''} 
                          onChange={e => handleChange('otherAccidents', e.target.value)} 
                          placeholder="Décrivez les autres accidents"
                        />
                      </div>
                      <div>
                        <Label htmlFor="nonCompensableOccupationalDiseases">Maladies professionnelles non indemnisables</Label>
                        <textarea 
                          id="nonCompensableOccupationalDiseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.nonCompensableOccupationalDiseases || ''} 
                          onChange={e => handleChange('nonCompensableOccupationalDiseases', e.target.value)} 
                          placeholder="Décrivez les maladies professionnelles non indemnisables"
                        />
                      </div>
                      <div>
                        <Label htmlFor="compensableOccupationalDiseases">Maladies professionnelles indemnisables</Label>
                        <textarea 
                          id="compensableOccupationalDiseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.compensableOccupationalDiseases || ''} 
                          onChange={e => handleChange('compensableOccupationalDiseases', e.target.value)} 
                          placeholder="Décrivez les maladies professionnelles indemnisables"
                        />
                      </div>
                      <div>
                        <Label htmlFor="poisoningOtherThanOccupationalPoisonings">Intoxications (hors professionnelles)</Label>
                        <textarea 
                          id="poisoningOtherThanOccupationalPoisonings" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                          value={form.poisoningOtherThanOccupationalPoisonings || ''} 
                          onChange={e => handleChange('poisoningOtherThanOccupationalPoisonings', e.target.value)} 
                          placeholder="Décrivez les intoxications hors professionnelles"
                        />
                      </div>
                    </div>
                  </div>
                  
                  {/* Vaccinations */}
                  <div className="space-y-2">
                    <Label>Vaccinations</Label>
                    <div className="space-y-4">
                      {form.vaccinations && form.vaccinations.length > 0 ? (
                        <div className="border rounded-lg overflow-hidden">
                          <table className="w-full">
                            <thead className="bg-slate-100 dark:bg-slate-700">
                              <tr>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Nom du vaccin</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Date</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Injections sérum</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Date injections</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Actions</th>
                              </tr>
                            </thead>
                            <tbody>
                              {form.vaccinations.map((vax: any, idx: number) => (
                                <tr key={idx} className="border-t border-slate-200 dark:border-slate-600">
                                  <td className="p-3">
                                    <input 
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vax.name || ''} 
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vax, name: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                      placeholder="Nom du vaccin"
                                    />
                                  </td>
                                  <td className="p-3">
                                    <input 
                                      type="date"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vax.date ? vax.date.substring(0, 10) : ''} 
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vax, date: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                    />
                                  </td>
                                  <td className="p-3">
                                    <input 
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vax.serumInjections || ''} 
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vax, serumInjections: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                      placeholder="Injections sérum"
                                    />
                                  </td>
                                  <td className="p-3">
                                    <input 
                                      type="date"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vax.serumInjectionsDate ? vax.serumInjectionsDate.substring(0, 10) : ''} 
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vax, serumInjectionsDate: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                    />
                                  </td>
                                  <td className="p-3">
                                    <Button 
                                      type="button" 
                                      variant="outline" 
                                      size="sm"
                                      onClick={() => {
                                        const updated = (form.vaccinations || []).filter((_: any, i: number) => i !== idx);
                                        handleChange('vaccinations', updated);
                                      }}
                                      className="text-red-600 border-red-300 hover:bg-red-50 dark:hover:bg-red-900/20"
                                    >
                                      <Trash2 className="h-4 w-4 mr-1" />
                                      Supprimer
                                    </Button>
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      ) : (
                        <div className="text-sm text-slate-500 text-center py-4 border border-dashed rounded-lg">
                          Aucune vaccination ajoutée
                        </div>
                      )}
                      <Button 
                        type="button" 
                        onClick={() => handleChange('vaccinations', [...(form.vaccinations || []), { name: '', date: '', serumInjections: '', serumInjectionsDate: '' }])}
                        className="w-full text-white"
                        style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                      >
                        <Plus className="h-4 w-4 mr-2" />
                        Ajouter une vaccination
                      </Button>
                    </div>
                  </div>
                </div>
              </CollapsibleContent>
            </Collapsible>

            {/* Historique de travail */}
            <Collapsible open={openSections.workHistory} onOpenChange={() => toggleSection('workHistory')}>
              <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antécédents professionnels</span>
                {openSections.workHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
              </CollapsibleTrigger>
              <CollapsibleContent className="pt-4">
                <div className="space-y-4">
                  {form.workHistory && form.workHistory.length > 0 ? (
                    <div className="border rounded-lg overflow-hidden">
                      <table className="w-full">
                        <thead className="bg-slate-100 dark:bg-slate-700">
                          <tr>
                            <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Entreprise</th>
                            <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Titre du poste</th>
                            <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Date d'entrée</th>
                            <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Date de sortie</th>
                            <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Actions</th>
                          </tr>
                        </thead>
                        <tbody>
                          {form.workHistory.map((work: any, idx: number) => (
                            <tr key={idx} className="border-t border-slate-200 dark:border-slate-600">
                              <td className="p-3">
                                <Input 
                                  value={work.companyName || ''} 
                                  onChange={e => {
                                    const updated = [...(form.workHistory || [])];
                                    updated[idx] = { ...work, companyName: e.target.value };
                                    handleChange('workHistory', updated);
                                  }}
                                  placeholder="Nom de l'entreprise"
                                />
                              </td>
                              <td className="p-3">
                                <Input 
                                  value={work.jobTitle || ''} 
                                  onChange={e => {
                                    const updated = [...(form.workHistory || [])];
                                    updated[idx] = { ...work, jobTitle: e.target.value };
                                    handleChange('workHistory', updated);
                                  }}
                                  placeholder="Titre du poste"
                                />
                              </td>
                              <td className="p-3">
                                <Input 
                                  type="date"
                                  value={work.entryDate ? work.entryDate.substring(0, 10) : ''} 
                                  onChange={e => {
                                    const updated = [...(form.workHistory || [])];
                                    updated[idx] = { ...work, entryDate: e.target.value };
                                    handleChange('workHistory', updated);
                                  }}
                                />
                              </td>
                              <td className="p-3">
                                <Input 
                                  type="date"
                                  value={work.leavingDate ? work.leavingDate.substring(0, 10) : ''} 
                                  onChange={e => {
                                    const updated = [...(form.workHistory || [])];
                                    updated[idx] = { ...work, leavingDate: e.target.value };
                                    handleChange('workHistory', updated);
                                  }}
                                />
                              </td>
                              <td className="p-3">
                                <Button 
                                  type="button" 
                                  variant="outline" 
                                  size="sm"
                                  onClick={() => {
                                    const updated = (form.workHistory || []).filter((_: any, i: number) => i !== idx);
                                    handleChange('workHistory', updated);
                                  }}
                                  className="text-red-600 border-red-300 hover:bg-red-50 dark:hover:bg-red-900/20"
                                >
                                  Supprimer
                                </Button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  ) : (
                    <div className="text-sm text-slate-500 text-center py-4 border border-dashed rounded-lg">
                      Aucun historique de travail ajouté
                    </div>
                  )}
                  <Button 
                    type="button" 
                    onClick={() => handleChange('workHistory', [...(form.workHistory || []), { company: '', jobTitle: '', entryDate: '', leavingDate: '' }])}
                    className="w-full text-white"
                    style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                  >
                    <Plus className="h-4 w-4 mr-2" />
                    Ajouter un emploi précédent
                  </Button>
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
                  <div>
                    <Label htmlFor="ascendantsHistory">Ascendants</Label>
                    <textarea 
                      id="ascendantsHistory" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                      value={form.ascendantsHistory || ''} 
                      onChange={e => handleChange('ascendantsHistory', e.target.value)} 
                      placeholder="Antécédents des ascendants"
                    />
                  </div>
                  <div>
                    <Label htmlFor="spouseHistory">Conjoint</Label>
                    <textarea 
                      id="spouseHistory" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                      value={form.spouseHistory || ''} 
                      onChange={e => handleChange('spouseHistory', e.target.value)} 
                      placeholder="Antécédents du conjoint"
                    />
                  </div>
                  <div>
                    <Label htmlFor="childrenHistory">Enfants</Label>
                    <textarea 
                      id="childrenHistory" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                      value={form.childrenHistory || ''} 
                      onChange={e => handleChange('childrenHistory', e.target.value)} 
                      placeholder="Antécédents des enfants"
                    />
                  </div>
                  <div>
                    <Label htmlFor="collateralsHistory">Collatéraux</Label>
                    <textarea 
                      id="collateralsHistory" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[100px] resize-vertical"
                      value={form.collateralsHistory || ''} 
                      onChange={e => handleChange('collateralsHistory', e.target.value)} 
                      placeholder="Antécédents des collatéraux"
                    />
                  </div>
                  <div className="md:col-span-2">
                    <Label htmlFor="familyHistoryNote">Note sur les antécédents familiaux</Label>
                    <textarea 
                      id="familyHistoryNote" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[120px] resize-vertical"
                      value={form.familyHistoryNote || ''} 
                      onChange={e => handleChange('familyHistoryNote', e.target.value)} 
                      placeholder="Notes supplémentaires sur les antécédents familiaux"
                    />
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
                  <div>
                    <Label>Date d'examen médical</Label>
                    <input 
                      type="date" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                      value={form.medicalExaminationDate || ''} 
                      onChange={e => handleChange('medicalExaminationDate', e.target.value)} 
                    />
                  </div>
                  <div>
                    <Label>Docteur</Label>
                    <input 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                      value={form.doctor || ''} 
                      onChange={e => handleChange('doctor', e.target.value)} 
                      placeholder="Nom du docteur"
                    />
                  </div>
                  <div>
                    <Label>Denture</Label>
                    <input 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                      value={form.teeth || ''} 
                      onChange={e => handleChange('teeth', e.target.value)} 
                      placeholder="État de la denture"
                    />
                  </div>
                  <div>
                    <Label>Téguments</Label>
                    <input 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                      value={form.integuments || ''} 
                      onChange={e => handleChange('integuments', e.target.value)} 
                      placeholder="État des téguments"
                    />
                  </div>
                  <div>
                    <Label>Tailles(cm)</Label>
                    <input 
                      type="number" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                      value={(form.height as any) || ''} 
                      onChange={e => handleChange('height', e.target.value)} 
                      placeholder="Taille en cm"
                    />
                  </div>
                  <div>
                    <Label>Poids (kg)</Label>
                    <input 
                      type="number" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                      value={(form.weight as any) || ''} 
                      onChange={e => handleChange('weight', e.target.value)} 
                      placeholder="Poids en kg"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <Label>Groupe sanguin</Label>
                      <Select value={form.bloodType || ''} onValueChange={v => handleChange('bloodType', v)}>
                        <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                          <SelectValue placeholder="Type" />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="A">A</SelectItem>
                          <SelectItem value="B">B</SelectItem>
                          <SelectItem value="AB">AB</SelectItem>
                          <SelectItem value="O">O</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div>
                      <Label>Rhésus</Label>
                      <Select value={form.bloodSign || ''} onValueChange={v => handleChange('bloodSign', v)}>
                        <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                          <SelectValue placeholder="Rhésus" />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="+">+</SelectItem>
                          <SelectItem value="-">-</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                  
                  {/* Vision and Audition */}
                  <div>
                    <Label>Vision et audition</Label>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mt-2">
                      <div>
                        <Label htmlFor="leftEyeFarVision">Œil gauche (vision de loin)</Label>
                        <input 
                          id="leftEyeFarVision" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.leftEyeFarVision || ''} 
                          onChange={e => handleChange('leftEyeFarVision', e.target.value)} 
                          placeholder="Vision de loin œil gauche"
                        />
                      </div>
                      <div>
                        <Label htmlFor="rightEyeFarVision">Œil droit (vision de loin)</Label>
                        <input 
                          id="rightEyeFarVision" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.rightEyeFarVision || ''} 
                          onChange={e => handleChange('rightEyeFarVision', e.target.value)} 
                          placeholder="Vision de loin œil droit"
                        />
                      </div>
                      <div>
                        <Label htmlFor="leftEyeNearVision">Œil gauche (vision de près)</Label>
                        <input 
                          id="leftEyeNearVision" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.leftEyeNearVision || ''} 
                          onChange={e => handleChange('leftEyeNearVision', e.target.value)} 
                          placeholder="Vision de près œil gauche"
                        />
                      </div>
                      <div>
                        <Label htmlFor="rightEyeNearVision">Œil droit (vision de près)</Label>
                        <input 
                          id="rightEyeNearVision" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.rightEyeNearVision || ''} 
                          onChange={e => handleChange('rightEyeNearVision', e.target.value)} 
                          placeholder="Vision de près œil droit"
                        />
                      </div>
                      <div>
                        <Label htmlFor="leftEarHearing">Audition oreille gauche</Label>
                        <input 
                          id="leftEarHearing" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.leftEarHearing || ''} 
                          onChange={e => handleChange('leftEarHearing', e.target.value)} 
                          placeholder="Audition oreille gauche"
                        />
                      </div>
                      <div>
                        <Label htmlFor="rightEarHearing">Audition oreille droite</Label>
                        <input 
                          id="rightEarHearing" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.rightEarHearing || ''} 
                          onChange={e => handleChange('rightEarHearing', e.target.value)} 
                          placeholder="Audition oreille droite"
                        />
                      </div>
                    </div>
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
                  <div className="space-y-2">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      {/* Respiratory System */}
                      <div>
                        <Label htmlFor="respiratorySystem_rhino">Rhino</Label>
                        <input 
                          id="respiratorySystem_rhino" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.respiratorySystem?.rhino || ''} 
                          onChange={e => handleChange('respiratorySystem.rhino', e.target.value)} 
                          placeholder="État du rhino"
                        />
                      </div>
                      <div>
                        <Label htmlFor="respiratorySystem_pharynx">Pharynx</Label>
                        <input 
                          id="respiratorySystem_pharynx" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.respiratorySystem?.pharynx || ''} 
                          onChange={e => handleChange('respiratorySystem.pharynx', e.target.value)} 
                          placeholder="État du pharynx"
                        />
                      </div>
                      <div>
                        <Label htmlFor="respiratorySystem_lungs">Poumons</Label>
                        <input 
                          id="respiratorySystem_lungs" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.respiratorySystem?.lungs || ''} 
                          onChange={e => handleChange('respiratorySystem.lungs', e.target.value)} 
                          placeholder="État des poumons"
                        />
                      </div>
                      <div>
                        <Label htmlFor="respiratorySystem_pleura">Plèvre</Label>
                        <input 
                          id="respiratorySystem_pleura" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.respiratorySystem?.pleura || ''} 
                          onChange={e => handleChange('respiratorySystem.pleura', e.target.value)} 
                          placeholder="État de la plèvre"
                        />
                      </div>
                      {/* Circulatory System */}
                      <div>
                        <Label htmlFor="circulatorySystem_heartAndVessels">Cœur et vaisseaux</Label>
                        <input 
                          id="circulatorySystem_heartAndVessels" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.circulatorySystem?.heartAndVessels || ''} 
                          onChange={e => handleChange('circulatorySystem.heartAndVessels', e.target.value)} 
                          placeholder="État du cœur et vaisseaux"
                        />
                      </div>
                      <div>
                        <Label htmlFor="circulatorySystem_pulse">Pouls</Label>
                        <input 
                          id="circulatorySystem_pulse" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.circulatorySystem?.pulse || ''} 
                          onChange={e => handleChange('circulatorySystem.pulse', e.target.value)} 
                          placeholder="Pouls"
                        />
                      </div>
                      <div>
                        <Label htmlFor="circulatorySystem_bloodPressure">Pression artérielle</Label>
                        <input 
                          id="circulatorySystem_bloodPressure" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.circulatorySystem?.bloodPressure || ''} 
                          onChange={e => handleChange('circulatorySystem.bloodPressure', e.target.value)} 
                          placeholder="Pression artérielle"
                        />
                      </div>
                      <div>
                        <Label htmlFor="circulatorySystem_varicoseVeins">Varices</Label>
                        <input 
                          id="circulatorySystem_varicoseVeins" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.circulatorySystem?.varicoseVeins || ''} 
                          onChange={e => handleChange('circulatorySystem.varicoseVeins', e.target.value)} 
                          placeholder="Présence de varices"
                        />
                      </div>
                      {/* Abdomen Details */}
                      <div>
                        <Label htmlFor="abdomenDetails_stomach">Estomac</Label>
                        <input 
                          id="abdomenDetails_stomach" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.abdomenDetails?.stomach || ''} 
                          onChange={e => handleChange('abdomenDetails.stomach', e.target.value)} 
                          placeholder="État de l'estomac"
                        />
                      </div>
                      <div>
                        <Label htmlFor="abdomenDetails_intestines">Intestins</Label>
                        <input 
                          id="abdomenDetails_intestines" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.abdomenDetails?.intestines || ''} 
                          onChange={e => handleChange('abdomenDetails.intestines', e.target.value)} 
                          placeholder="État des intestins"
                        />
                      </div>
                      <div>
                        <Label htmlFor="abdomenDetails_liver">Foie</Label>
                        <input 
                          id="abdomenDetails_liver" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.abdomenDetails?.liver || ''} 
                          onChange={e => handleChange('abdomenDetails.liver', e.target.value)} 
                          placeholder="État du foie"
                        />
                      </div>
                      <div>
                        <Label htmlFor="abdomenDetails_walls">Parois</Label>
                        <input 
                          id="abdomenDetails_walls" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.abdomenDetails?.walls || ''} 
                          onChange={e => handleChange('abdomenDetails.walls', e.target.value)} 
                          placeholder="État des parois"
                        />
                      </div>
                      <div>
                        <Label htmlFor="abdomenDetails_hernias">Hernies</Label>
                        <input 
                          id="abdomenDetails_hernias" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.abdomenDetails?.hernias || ''} 
                          onChange={e => handleChange('abdomenDetails.hernias', e.target.value)} 
                          placeholder="Présence de hernies"
                        />
                      </div>
                      <div>
                        <Label htmlFor="abdomenDetails_ptosis">Ptosis</Label>
                        <input 
                          id="abdomenDetails_ptosis" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.abdomenDetails?.ptosis || ''} 
                          onChange={e => handleChange('abdomenDetails.ptosis', e.target.value)} 
                          placeholder="Ptosis"
                        />
                      </div>
                      {/* Genitourinary System */}
                      <div>
                        <Label htmlFor="genitourinarySystemDetails_urinary">Urinaire</Label>
                        <input 
                          id="genitourinarySystemDetails_urinary" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.genitourinarySystemDetails?.urinary || ''} 
                          onChange={e => handleChange('genitourinarySystemDetails.urinary', e.target.value)} 
                          placeholder="Système urinaire"
                        />
                      </div>
                      <div>
                        <Label htmlFor="genitourinarySystemDetails_genital">Génital</Label>
                        <input 
                          id="genitourinarySystemDetails_genital" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.genitourinarySystemDetails?.genital || ''} 
                          onChange={e => handleChange('genitourinarySystemDetails.genital', e.target.value)} 
                          placeholder="Système génital"
                        />
                      </div>
                      <div>
                        <Label htmlFor="genitourinarySystemDetails_albumin">Albumine</Label>
                        <input 
                          id="genitourinarySystemDetails_albumin" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.genitourinarySystemDetails?.albumin || ''} 
                          onChange={e => handleChange('genitourinarySystemDetails.albumin', e.target.value)} 
                          placeholder="Taux d'albumine"
                        />
                      </div>
                      <div>
                        <Label htmlFor="genitourinarySystemDetails_sugar">Sucre</Label>
                        <input 
                          id="genitourinarySystemDetails_sugar" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.genitourinarySystemDetails?.sugar || ''} 
                          onChange={e => handleChange('genitourinarySystemDetails.sugar', e.target.value)} 
                          placeholder="Taux de sucre"
                        />
                      </div>
                      <div>
                        <Label htmlFor="genitourinarySystemDetails_period">Règle</Label>
                        <input 
                          id="genitourinarySystemDetails_period" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.genitourinarySystemDetails?.period || ''} 
                          onChange={e => handleChange('genitourinarySystemDetails.period', e.target.value)} 
                          placeholder="Cycles menstruels"
                        />
                      </div>
                      {/* Other systems */}
                      <div>
                        <Label htmlFor="spleen">Rate</Label>
                        <input 
                          id="spleen" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.spleen || ''} 
                          onChange={e => handleChange('spleen', e.target.value)} 
                          placeholder="État de la rate"
                        />
                      </div>
                      <div>
                        <Label htmlFor="lymphNodes">Ganglions</Label>
                        <input 
                          id="lymphNodes" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.lymphNodes || ''} 
                          onChange={e => handleChange('lymphNodes', e.target.value)} 
                          placeholder="État des ganglions"
                        />
                      </div>
                      <div>
                        <Label htmlFor="endocrinesGlands">Glandes endocrines</Label>
                        <input 
                          id="endocrinesGlands" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.endocrinesGlands || ''} 
                          onChange={e => handleChange('endocrinesGlands', e.target.value)} 
                          placeholder="État des glandes endocrines"
                        />
                      </div>
                      <div>
                        <Label htmlFor="neuropsyche">Neuro-psychime</Label>
                        <input 
                          id="neuropsyche" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.neuropsyche || ''} 
                          onChange={e => handleChange('neuropsyche', e.target.value)} 
                          placeholder="Neuro-psychisme"
                        />
                      </div>
                      <div>
                        <Label htmlFor="tremor">Tremblement</Label>
                        <input 
                          id="tremor" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.tremor || ''} 
                          onChange={e => handleChange('tremor', e.target.value)} 
                          placeholder="Présence de tremblements"
                        />
                      </div>
                      <div>
                        <Label htmlFor="balance">Équilibre</Label>
                        <input 
                          id="balance" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.balance || ''} 
                          onChange={e => handleChange('balance', e.target.value)} 
                          placeholder="État de l'équilibre"
                        />
                      </div>
                      <div>
                        <Label htmlFor="tendons">Tendinaux</Label>
                        <input 
                          id="tendons" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.tendons || ''} 
                          onChange={e => handleChange('tendons', e.target.value)} 
                          placeholder="Réflexes tendineux"
                        />
                      </div>
                      <div>
                        <Label htmlFor="eyepieces">Oculaires</Label>
                        <input 
                          id="eyepieces" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.eyepieces || ''} 
                          onChange={e => handleChange('eyepieces', e.target.value)} 
                          placeholder="Réflexes oculaires"
                        />
                      </div>
                      <div>
                        <Label htmlFor="contagiousDiseases">Affections contagieuses</Label>
                        <input 
                          id="contagiousDiseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.contagiousDiseases || ''} 
                          onChange={e => handleChange('contagiousDiseases', e.target.value)} 
                          placeholder="Affections contagieuses"
                        />
                      </div>
                      <div>
                        <Label htmlFor="serologicalReactions">Réactions sérologiques</Label>
                        <input 
                          id="serologicalReactions" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.serologicalReactions || ''} 
                          onChange={e => handleChange('serologicalReactions', e.target.value)} 
                          placeholder="Réactions sérologiques"
                        />
                      </div>
                    </div>
                  </div>

                  {/* Special Examinations */}
                  <div className="space-y-2">
                    <Label>Examens spéciaux</Label>
                    <div className="space-y-4">
                      {form.specialExaminations && form.specialExaminations.length > 0 ? (
                        <div className="border rounded-lg overflow-hidden">
                          <table className="w-full">
                            <thead className="bg-slate-100 dark:bg-slate-700">
                              <tr>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Type d'examen</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Date</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Résultat</th>
                                <th className="text-left p-3 font-medium text-slate-700 dark:text-slate-200">Actions</th>
                              </tr>
                            </thead>
                            <tbody>
                              {form.specialExaminations.map((exam: any, idx: number) => (
                                <tr key={idx} className="border-t border-slate-200 dark:border-slate-600">
                                  <td className="p-3">
                                    <input 
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={exam.type || ''} 
                                      onChange={e => {
                                        const updated = [...(form.specialExaminations || [])];
                                        updated[idx] = { ...exam, type: e.target.value };
                                        handleChange('specialExaminations', updated);
                                      }}
                                      placeholder="Type d'examen"
                                    />
                                  </td>
                                  <td className="p-3">
                                    <input 
                                      type="date"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={exam.date ? exam.date.substring(0, 10) : ''} 
                                      onChange={e => {
                                        const updated = [...(form.specialExaminations || [])];
                                        updated[idx] = { ...exam, date: e.target.value };
                                        handleChange('specialExaminations', updated);
                                      }}
                                    />
                                  </td>
                                  <td className="p-3">
                                    <input 
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={exam.result || ''} 
                                      onChange={e => {
                                        const updated = [...(form.specialExaminations || [])];
                                        updated[idx] = { ...exam, result: e.target.value };
                                        handleChange('specialExaminations', updated);
                                      }}
                                      placeholder="Résultat"
                                    />
                                  </td>
                                  <td className="p-3">
                                    <Button 
                                      type="button" 
                                      variant="outline" 
                                      size="sm"
                                      onClick={() => {
                                        const updated = (form.specialExaminations || []).filter((_: any, i: number) => i !== idx);
                                        handleChange('specialExaminations', updated);
                                      }}
                                      className="text-red-600 border-red-300 hover:bg-red-50 dark:hover:bg-red-900/20"
                                    >
                                      Supprimer
                                    </Button>
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      ) : (
                        <div className="text-sm text-slate-500 text-center py-4 border border-dashed rounded-lg">
                          Aucun examen spécial ajouté
                        </div>
                      )}
                      <Button 
                        type="button" 
                        onClick={() => handleChange('specialExaminations', [...(form.specialExaminations || []), { type: '', date: '', result: '' }])}
                        className="w-full text-white"
                        style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                      >
                        <Plus className="h-4 w-4 mr-2" />
                        Ajouter un examen spécial
                      </Button>
                    </div>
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
                                    <div>
                                      <Label htmlFor="subjectPresenting">Sujet présentant</Label>
                                      <input 
                                        id="subjectPresenting" 
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={form?.subjectPresenting || ''} 
                                        onChange={e => handleChange('subjectPresenting', e.target.value)} 
                                        placeholder="Sujet présentant"
                                      />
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
                <div className="grid grid-cols-1 gap-4">
                  <div>
                    <Label>Aptitude au travail</Label>
                    <Select value={form.workAbility || ''} onValueChange={v => handleChange('workAbility', v)}>
                      <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                        <SelectValue placeholder="Aptitude au travail" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="Apte">Apte</SelectItem>
                        <SelectItem value="Inapte">Inapte</SelectItem>
                        <SelectItem value="Apte avec restrictions">Apte avec restrictions</SelectItem>
                        <SelectItem value="Apte temporairement">Apte temporairement</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="medicalConclusions">Conclusions médicales</Label>
                    <textarea 
                      id="medicalConclusions" 
                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[120px] resize-vertical"
                      value={form.medicalConclusions || ''} 
                      onChange={e => handleChange('medicalConclusions', e.target.value)} 
                      placeholder="Conclusions médicales détaillées"
                    />
                  </div>
                  <div>
                  <Label htmlFor="doctorObservations">Observations du médecin</Label>
                  <textarea 
                    id="doctorObservations" 
                    className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[120px] resize-vertical"
                    value={form.doctorObservations || ''} 
                    onChange={e => handleChange('doctorObservations', e.target.value)} 
                    placeholder="Observations du médecin"
                  />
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
                  <Collapsible>
                    <CollapsibleTrigger className="flex items-center justify-between w-full p-3 rounded-lg bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">
                      <span className="text-md font-medium text-slate-800 dark:text-slate-200">Biométrie</span>
                      <ChevronDown className="h-4 w-4" />
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pt-3">
                      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Taille (cm)</label>
                          <input
                            type="number"
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.workRecord?.biometry?.height || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              biometry: {
                                ...form.workRecord?.biometry,
                                height: e.target.value
                              }
                            })}
                            placeholder="Taille en cm"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Périmètre thoracique (cm)</label>
                          <input
                            type="number"
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.workRecord?.biometry?.chestCircumference || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              biometry: {
                                ...form.workRecord?.biometry,
                                chestCircumference: e.target.value
                              }
                            })}
                            placeholder="Tour de poitrine en cm"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Poids (kg)</label>
                          <input
                            type="number"
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.workRecord?.biometry?.weight || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              biometry: {
                                ...form.workRecord?.biometry,
                                weight: e.target.value
                              }
                            })}
                            placeholder="Poids en kg"
                          />
                        </div>
                      </div>
                    </CollapsibleContent>
                  </Collapsible>

                  {/* Organes des sens */}
                  <Collapsible>
                    <CollapsibleTrigger className="flex items-center justify-between w-full p-3 rounded-lg bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">
                      <span className="text-md font-medium text-slate-800 dark:text-slate-200">Organes des sens</span>
                      <ChevronDown className="h-4 w-4" />
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pt-3">
                      <div className="space-y-4">
                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Vision de près</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.vision?.near || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  vision: {
                                    ...form.workRecord?.sensoryOrgans?.vision,
                                    near: e.target.value
                                  }
                                }
                              })}
                              placeholder="Vision de près"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Vision de loin</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.vision?.far || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  vision: {
                                    ...form.workRecord?.sensoryOrgans?.vision,
                                    far: e.target.value
                                  }
                                }
                              })}
                              placeholder="Vision de loin"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Vision des couleurs</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.vision?.colors || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  vision: {
                                    ...form.workRecord?.sensoryOrgans?.vision,
                                    colors: e.target.value
                                  }
                                }
                              })}
                              placeholder="Vision des couleurs"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Audition</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.hearing || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  hearing: e.target.value
                                }
                              })}
                              placeholder="Audition"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Équilibre</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.balance || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  balance: e.target.value
                                }
                              })}
                              placeholder="Équilibre"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Station debout</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.abilityToStand || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  abilityToStand: e.target.value
                                }
                              })}
                              placeholder="Capacité à rester debout"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Mouvements - Tronc</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.movementsTrunk || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  movementsTrunk: e.target.value
                                }
                              })}
                              placeholder="Mouvements du tronc"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Mouvements - Bassin</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.movementsPelvis || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  movementsPelvis: e.target.value
                                }
                              })}
                              placeholder="Mouvements du bassin"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Valeur musculaire - Tronc</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.muscularStrengthTrunk || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  muscularStrengthTrunk: e.target.value
                                }
                              })}
                              placeholder="Force musculaire du tronc"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Valeur musculaire - Bassin</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.sensoryOrgans?.muscularStrengthPelvis || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                sensoryOrgans: {
                                  ...form.workRecord?.sensoryOrgans,
                                  muscularStrengthPelvis: e.target.value
                                }
                              })}
                              placeholder="Force musculaire du bassin"
                            />
                          </div>
                        </div>
                      </div>
                    </CollapsibleContent>
                  </Collapsible>

                  {/* Tolérance aux agents */}
                  <Collapsible>
                    <CollapsibleTrigger className="flex items-center justify-between w-full p-3 rounded-lg bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">
                      <span className="text-md font-medium text-slate-800 dark:text-slate-200">Tolérance aux agents</span>
                      <ChevronDown className="h-4 w-4" />
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pt-3">
                      <div className="grid grid-cols-1 gap-4">
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Mécaniques (Trépidation)</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={2}
                            value={form.workRecord?.toleranceToAgents?.mechanical || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              toleranceToAgents: {
                                ...form.workRecord?.toleranceToAgents,
                                mechanical: e.target.value
                              }
                            })}
                            placeholder="Tolérance aux agents mécaniques"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Physique (Intempérance)</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={2}
                            value={form.workRecord?.toleranceToAgents?.physicalTolerance || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              toleranceToAgents: {
                                ...form.workRecord?.toleranceToAgents,
                                physicalTolerance: e.target.value
                              }
                            })}
                            placeholder="Tolérance aux agents physiques"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Physique (Tempérance)</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={2}
                            value={form.workRecord?.toleranceToAgents?.physicalIntolerance || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              toleranceToAgents: {
                                ...form.workRecord?.toleranceToAgents,
                                physicalIntolerance: e.target.value
                              }
                            })}
                            placeholder="Intolérance aux agents physiques"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Chimiques - Irritants téguments</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={2}
                            value={form.workRecord?.toleranceToAgents?.chemicalSkinIrritants || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              toleranceToAgents: {
                                ...form.workRecord?.toleranceToAgents,
                                chemicalSkinIrritants: e.target.value
                              }
                            })}
                            placeholder="Tolérance aux irritants cutanés chimiques"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Chimiques - Irritants respiratoires</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={2}
                            value={form.workRecord?.toleranceToAgents?.chemicalRespiratoryIrritants || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              toleranceToAgents: {
                                ...form.workRecord?.toleranceToAgents,
                                chemicalRespiratoryIrritants: e.target.value
                              }
                            })}
                            placeholder="Tolérance aux irritants respiratoires chimiques"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Chimiques - Agents toxiques</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={2}
                            value={form.workRecord?.toleranceToAgents?.chemicalToxicAgents || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              toleranceToAgents: {
                                ...form.workRecord?.toleranceToAgents,
                                chemicalToxicAgents: e.target.value
                              }
                            })}
                            placeholder="Tolérance aux agents toxiques chimiques"
                          />
                        </div>
                      </div>
                    </CollapsibleContent>
                  </Collapsible>

                  {/* Conditions de travail */}
                  <Collapsible>
                    <CollapsibleTrigger className="flex items-center justify-between w-full p-3 rounded-lg bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">
                      <span className="text-md font-medium text-slate-800 dark:text-slate-200">Conditions de travail</span>
                      <ChevronDown className="h-4 w-4" />
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pt-3">
                      <div className="grid grid-cols-1 gap-4">
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Horaires de travail</label>
                          <input
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.workRecord?.workConditions?.workingHours || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              workConditions: {
                                ...form.workRecord?.workConditions,
                                workingHours: e.target.value
                              }
                            })}
                            placeholder="Horaires de travail"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Déplacements</label>
                          <input
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.workRecord?.workConditions?.travelRequirements || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              workConditions: {
                                ...form.workRecord?.workConditions,
                                travelRequirements: e.target.value
                              }
                            })}
                            placeholder="Exigences de déplacement"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Bilan générale</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={3}
                            value={form.workRecord?.workConditions?.generalAssessment || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              workConditions: {
                                ...form.workRecord?.workConditions,
                                generalAssessment: e.target.value
                              }
                            })}
                            placeholder="Évaluation générale des conditions de travail"
                          />
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Conclusion</label>
                          <textarea
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            rows={3}
                            value={form.workRecord?.workConditions?.conclusion || ''}
                            onChange={(e) => handleChange('workRecord', {
                              ...form.workRecord,
                              workConditions: {
                                ...form.workRecord?.workConditions,
                                conclusion: e.target.value
                              }
                            })}
                            placeholder="Conclusion sur les conditions de travail"
                          />
                        </div>
                      </div>
                    </CollapsibleContent>
                  </Collapsible>

                  {/* Psychotechnique */}
                  <Collapsible>
                    <CollapsibleTrigger className="flex items-center justify-between w-full p-3 rounded-lg bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">
                      <span className="text-md font-medium text-slate-800 dark:text-slate-200">Psychotechnique</span>
                      <ChevronDown className="h-4 w-4" />
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pt-3">
                      <div className="space-y-4">
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Coefficient de fatigue hors travail</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.psychotechnical?.fatigueOutsideWork || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  fatigueOutsideWork: e.target.value
                                }
                              })}
                              placeholder="Fatigue en dehors du travail"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Niveau scolaire</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.psychotechnical?.educationLevel || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  educationLevel: e.target.value
                                }
                              })}
                              placeholder="Niveau d'instruction"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Apprentissage</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.psychotechnical?.apprenticeship || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  apprenticeship: e.target.value
                                }
                              })}
                              placeholder="Apprentissage"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Certificat CAP</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.psychotechnical?.certificateCAP || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  certificateCAP: e.target.value
                                }
                              })}
                              placeholder="Certificat CAP"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Goût du sujet</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.psychotechnical?.personalInterests || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  personalInterests: e.target.value
                                }
                              })}
                              placeholder="Intérêts personnels"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Travail monotone</label>
                            <input
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form.workRecord?.psychotechnical?.monotonousWorkTolerance || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  monotonousWorkTolerance: e.target.value
                                }
                              })}
                              placeholder="Tolérance au travail monotone"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Travail avec attention</label>
                            <Input
                              value={form.workRecord?.psychotechnical?.attentionWork || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  attentionWork: e.target.value
                                }
                              })}
                              placeholder="Travail d'attention"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Travail sur machine</label>
                            <Input
                              value={form.workRecord?.psychotechnical?.machineWork || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  machineWork: e.target.value
                                }
                              })}
                              placeholder="Travail sur machine"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Goût des responsabilités</label>
                            <Input
                              value={form.workRecord?.psychotechnical?.responsibilityAcceptance || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  responsibilityAcceptance: e.target.value
                                }
                              })}
                              placeholder="Acceptation des responsabilités"
                            />
                          </div>
                          <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Désir perfectionnement technique</label>
                            <Input
                              value={form.workRecord?.psychotechnical?.technicalImprovementDesire || ''}
                              onChange={(e) => handleChange('workRecord', {
                                ...form.workRecord,
                                psychotechnical: {
                                  ...form.workRecord?.psychotechnical,
                                  technicalImprovementDesire: e.target.value
                                }
                              })}
                              placeholder="Désir d'amélioration technique"
                            />
                          </div>
                        </div>
                        
                        {/* Examen psychotechnique */}
                        <div className="border-t border-slate-200 dark:border-slate-700 pt-4 mt-4">
                          <h4 className="text-sm font-medium text-slate-700 dark:text-slate-300 mb-3">Examen psychotechnique</h4>
                          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                            <div>
                              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Date</label>
                              <Input
                                type="date"
                                value={form.workRecord?.psychotechnical?.psychotechnicalExam?.date || ''}
                                onChange={(e) => handleChange('workRecord', {
                                  ...form.workRecord,
                                  psychotechnical: {
                                    ...form.workRecord?.psychotechnical,
                                    psychotechnicalExam: {
                                      ...form.workRecord?.psychotechnical?.psychotechnicalExam,
                                      date: e.target.value
                                    }
                                  }
                                })}
                              />
                            </div>
                            <div>
                              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Lieu</label>
                              <Input
                                value={form.workRecord?.psychotechnical?.psychotechnicalExam?.location || ''}
                                onChange={(e) => handleChange('workRecord', {
                                  ...form.workRecord,
                                  psychotechnical: {
                                    ...form.workRecord?.psychotechnical,
                                    psychotechnicalExam: {
                                      ...form.workRecord?.psychotechnical?.psychotechnicalExam,
                                      location: e.target.value
                                    }
                                  }
                                })}
                                placeholder="Lieu de l'examen"
                              />
                            </div>
                            <div>
                              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Numéro d'examen</label>
                              <Input
                                value={form.workRecord?.psychotechnical?.psychotechnicalExam?.examNumber || ''}
                                onChange={(e) => handleChange('workRecord', {
                                  ...form.workRecord,
                                  psychotechnical: {
                                    ...form.workRecord?.psychotechnical,
                                    psychotechnicalExam: {
                                      ...form.workRecord?.psychotechnical?.psychotechnicalExam,
                                      examNumber: e.target.value
                                    }
                                  }
                                })}
                                placeholder="Numéro d'examen"
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </CollapsibleContent>
                  </Collapsible>

                  {/* Historique des postes */}
                  <Collapsible>
                    <CollapsibleTrigger className="flex items-center justify-between w-full p-3 rounded-lg bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">
                      <span className="text-md font-medium text-slate-800 dark:text-slate-200">Emplois successifs</span>
                      <ChevronDown className="h-4 w-4" />
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pt-3">
                      <div className="space-y-4">
                        {form.workRecord?.jobHistory && form.workRecord?.jobHistory.length > 0 ? (
                          <div className="border rounded-lg overflow-hidden">
                            <table className="w-full">
                              <thead className="bg-slate-100 dark:bg-slate-700">
                                <tr>
                                  <th className="text-left p-3 border-b border-slate-200 dark:border-slate-600 text-slate-700 dark:text-slate-300 font-medium">Date de début</th>
                                  <th className="text-left p-3 border-b border-slate-200 dark:border-slate-600 text-slate-700 dark:text-slate-300 font-medium">Date de fin</th>
                                  <th className="text-left p-3 border-b border-slate-200 dark:border-slate-600 text-slate-700 dark:text-slate-300 font-medium">Poste</th>
                                  <th className="text-left p-3 border-b border-slate-200 dark:border-slate-600 text-slate-700 dark:text-slate-300 font-medium">Actions</th>
                                </tr>
                              </thead>
                              <tbody>
                                {form.workRecord?.jobHistory.map((job: any, idx: number) => (
                                  <tr key={idx} className="border-b border-slate-100 dark:border-slate-700 last:border-b-0">
                                    <td className="p-3">
                                      <input
                                        type="date"
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.startDate || ''}
                                        onChange={(e) => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...updated[idx], startDate: e.target.value };
                                          handleChange('workRecord', {
                                            ...form.workRecord,
                                            jobHistory: updated
                                          });
                                        }}
                                      />
                                    </td>
                                    <td className="p-3">
                                      <input
                                        type="date"
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.endDate || ''}
                                        onChange={(e) => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...updated[idx], endDate: e.target.value };
                                          handleChange('workRecord', {
                                            ...form.workRecord,
                                            jobHistory: updated
                                          });
                                        }}
                                      />
                                    </td>
                                    <td className="p-3">
                                      <input
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.position || ''}
                                        onChange={(e) => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...updated[idx], position: e.target.value };
                                          handleChange('workRecord', {
                                            ...form.workRecord,
                                            jobHistory: updated
                                          });
                                        }}
                                        placeholder="Nom du poste"
                                      />
                                    </td>
                                    <td className="p-3">
                                      <Button
                                        type="button"
                                        variant="destructive"
                                        size="sm"
                                        onClick={() => {
                                          const updated = (form.workRecord?.jobHistory || []).filter((_: any, i: number) => i !== idx);
                                          handleChange('workRecord', {
                                            ...form.workRecord,
                                            jobHistory: updated
                                          });
                                        }}
                                        className="text-white"
                                        style={{ 
                                          background: 'linear-gradient(135deg, #ef4444, #dc2626)',
                                          boxShadow: '0 4px 12px -2px #ef444440'
                                        }}
                                      >
                                        Supprimer
                                      </Button>
                                    </td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </div>
                        ) : (
                          <p className="text-slate-500 dark:text-slate-400 text-center py-8 border border-slate-200 dark:border-slate-700 rounded-lg">
                            Aucun poste ajouté. Cliquez sur "Ajouter un poste" pour commencer.
                          </p>
                        )}
                        <Button 
                          type="button" 
                          onClick={() => handleChange('workRecord', {
                            ...form.workRecord,
                            jobHistory: [...(form.workRecord?.jobHistory || []), { startDate: '', endDate: '', position: '' }]
                          })}
                          className="w-full text-white"
                          style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                        >
                          <Plus className="h-4 w-4 mr-2" />
                          Ajouter un poste
                        </Button>
                      </div>
                    </CollapsibleContent>
                  </Collapsible>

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
                <div className="space-y-4">
                  {/* Modern File Upload Box */}
                  <div
                    className={`mb-4 border-2 border-dashed rounded-lg p-6 flex flex-col items-center justify-center cursor-pointer transition-colors ${dragActive ? 'border-blue-500 bg-blue-50 dark:bg-slate-700/40' : 'border-slate-300 dark:border-slate-600 bg-slate-100/60 dark:bg-slate-800/60'}`}
                    onClick={handleBoxClick}
                    onDragEnter={handleDrag}
                    onDragOver={handleDrag}
                    onDragLeave={handleDrag}
                    onDrop={handleDrop}
                    style={{ minHeight: 120 }}
                  >
                    <input
                      ref={fileInputRef}
                      type="file"
                      multiple
                      className="hidden"
                      onChange={e => handleFileSelect(e.target.files)}
                      accept=".pdf,.doc,.docx,.jpg,.jpeg,.png,.gif"
                    />
                    <div className="flex flex-col items-center gap-2">
                      <span className="text-lg font-medium text-slate-700 dark:text-slate-200">Déposez vos fichiers ici</span>
                      <span className="text-sm text-slate-500 dark:text-slate-400">ou <span className="underline text-blue-600 dark:text-blue-400">parcourez les fichiers</span></span>
                      <span className="text-xs text-slate-400 mt-1">(PDF, Word, JPG, PNG, GIF, max 10 Mo)</span>
                    </div>
                  </div>

                  {/* Additional context for the patch */}
                  <div className="flex items-center gap-4">
                    {/* Placeholder for additional buttons or actions */}
                  </div>
                  
                  {selectedFiles.length > 0 && (
                    <div className="space-y-2">
                      <Label>Fichiers sélectionnés ({selectedFiles.length})</Label>
                      {selectedFiles.map((file, idx) => (
                        <div key={idx} className="flex items-center justify-between border rounded p-2">
                          <span className="text-sm">{file.name}</span>
                          <div className="flex gap-2">
                            <Button 
                              size="sm" 
                              variant="outline" 
                              className="border-red-300 dark:border-red-600 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                              onClick={() => removeSelectedFile(idx)}
                            >
                              <Trash2 className="h-4 w-4 mr-1"/>Supprimer
                            </Button>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </CollapsibleContent>
            </Collapsible>
            
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
