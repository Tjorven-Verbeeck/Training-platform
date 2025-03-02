export interface Training {
    id?: number;
    active: boolean;
    name: string;
    description: string;
    banner_path: string;
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}
