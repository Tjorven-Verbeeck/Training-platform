import { TicketState } from "./enums";

export interface Training {
    id: number; 
    active: boolean; 
    name:string;
    description:string;

    nameEnglish: string; 
    descriptionEnglish: string; 
    nameGerman: string; 
    descriptionGerman: string;  
    nameFrench: string; 
    descriptionFrench: string; 
    nameDutch: string; 
    descriptionDutch: string; 

    bannerBase64?: string;
    product: string;
    progressPercentage: number;
    examDuration?: number;
    minimumExamScore?: number;
    examPrice?: number;
    examActive: boolean;
    moduleCount?: number;
    time: string;

    modules?: ModuleDTO[];
    [key: string]: any;
}

export interface ModuleDTO {
    id: number;
    name: string;
    description: string;
    active: boolean;

    nameEnglish: string; 
    descriptionEnglish: string; 
    nameGerman: string; 
    descriptionGerman: string;  
    nameFrench: string; 
    descriptionFrench: string; 
    nameDutch: string; 
    descriptionDutch: string; 

    trainingID: number;
    time: string;
    components?: ComponentDTO[]
    questions?: QuestionDTO[];
    questionAmount?: number;
    [key: string]: any;

    progress: boolean; 
}

export interface ComponentDTO {
    id: number;
    active: boolean;
    text?: string;
    imagePath?: string;
    videoPath?: string
    textEnglish?: string;
    textDutch?: string;
    textGerman?: string;
    textFrench?: string;

    videoEnglish?: File | Blob;
    videoDutch?: File | Blob;
    videoGerman?: File | Blob;
    videoFrench?: File | Blob;

    imageEnglish?: File | Blob;
    imageDutch?: File | Blob;
    imageGerman?: File | Blob;
    imageFrench?: File | Blob;

    moduleId: number;
    
    mediaType?: string|null;
    base64Media?: string|null;

    base64MediaEnglish?: string|null;
    base64MediaDutch?: string|null;
    base64MediaGerman?: string|null;
    base64MediaFrench?: string|null;
    videoPathEnglish?: string;
    videoPathDutch?: string;
    videoPathGerman?: string;
    videoPathFrench?: string;
    
    [key: string]: any;
}

export interface QuestionDTO {
    textEnglish: string;
    textGerman: string;
    textFrench: string;
    textDutch: string;
    imageEnglish?: File | Blob;
    imageGerman?: File | Blob;
    imageFrench?: File | Blob;
    imageDutch?: File | Blob;
    pictureEnglish?: number[];
    pictureGerman?:  number[];
    pictureFrench?:  number[];
    pictureDutch?:   number[];
    previewUrls?: { [key: string]: string };
    options: OptionDTO[];
    [key: string]: any;
}

export interface OptionDTO {
    textEnglish: string;
    textGerman: string;
    textFrench: string;
    textDutch: string;
    isCorrect: boolean;
    [key: string]: any;
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}

export interface Progress{
    userId: number;
    componentId: number;
    comleted: boolean;
}

export interface SkipperDTO {
    userId: string;
    username: string;
    role: string;
    shipname: string;
    products: string[];
    firstname: string;
    lastname: string;
    trainings: Training[];
}

export interface Assignment{
    trainingId: number;
    skipperId: string;
    date: string;
    attemptsRemaining: number;
}

export interface AssignedTraining extends Training {
    assignmentDate?: string;
}

export interface ExamDTO {
    id: number;
    trainingId: number;
    examDuration: number;
    minimumcore: number;
    userId: number;
    questions: QuestionDTO[];
}
  
export interface certificateTemplate{
    pdfFile:  Blob  | null;
}

export interface SubmittedExamDTO {
    examId: number;
    userId: number;
    answers: {[questionId: number]: number[];};
}

export interface ExamResultDTO {
    id: number;
    score: number;
    maxScore: number;
    passed: boolean;
    submittedAt?: string;
    isOvertime: boolean;
}

export interface ExamRequest {
  skipperId?: string;
  trainingId?: number;
  skipperIds?: string[];
  trainingIds?: number[];
  firstName: string;
  lastName: string;
  company?: string;
  vatNumber?: string;
  email: string;
  address: string;
}

export interface ExamResultDetailsDTO {
    score: number;
    maxScore: number
    passed: boolean;
    submittedAt?: string;
    examId: number
    trainingId: number
    trainingNameEnglish: string;
    trainingNameGerman: string;
    trainingNameFrench: string;
    trainingNameDutch: string;
}

export interface Faq {
    id: number;
    question: string;
    answer: string;

    faqEnglish: string;
    answerEnglish: string;

    faqDutch: string;
    answerDutch: string;

    faqFrench: string;
    answerFrench: string;

    faqGerman: string;
    answerGerman: string;
}

export interface TicketDTO {
    id: number;
    title: string;
    description: string;
    category: string;
    answer: string;
    creationDate:string;
    state: TicketState;
}

export interface ResponseDTO {
  id: number;
  message: string;
  senderUserId: string;
  timestamp: string;
}

export interface CreateResponseDTO {
  message: string;
  senderUserId: string;
}