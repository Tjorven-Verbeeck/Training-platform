export interface Training {
    id?: number;
    active: boolean;
    name: string;
    description: string;
    banner_path: string;
    bannerBase64?: string;
}

export interface Module{
    id?: number;
    name: string;
    description: string;
    
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}
