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



    bannerPath?: string; 
    bannerBase64?: string;

    modules?: ModuleDTO[]; 
    [key: string]: any;
}

export interface ModuleDTO {
    id: number;
    name: string;
    description: string;
    active: boolean;
    trainingID: number;
    components?: ComponentDTO[]
}

export interface ComponentDTO {
    id: number;
    active: boolean;
    text?: string;
    imagePath?: string;
    videoPath?: string
    moduleId: number;
    
    mediaType: string|null;
    base64Media: string|null;
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}
