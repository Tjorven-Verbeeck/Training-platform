import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { CommonModule } from '@angular/common';
import { SaveServiceService } from '../../save-service.service';

@Component({
  selector: 'app-alltrainingoverview',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './alltrainingoverview.component.html',
  styleUrl: './alltrainingoverview.component.css'
})
export class AlltrainingoverviewComponent {
  training: Training[] | undefined;
  userData: any = [];
  products: any = ["All"];
  showTraining: Training[] | undefined;
  selectedProduct: string = "All";
  searchText: string = '';

  constructor(
    private service: TrainingService,
    private router: Router,
    private authService: AuthService,
    private saveService: SaveServiceService
  ) {}

  async ngOnInit() {
    this.service.getAllTraining().subscribe(p => {
      this.training = p;
      this.applyFilter(this.selectedProduct);
    });
    try {
      this.userData = await this.authService.getUserData();
      this.products = this.products.concat(this.userData.products);
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  navigateToEdit(id: number | undefined) {
    this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/edit-training', id]);
  }

  applyCombinedFilter() {
    const keyword = this.searchText?.toLowerCase() || '';
    this.showTraining = this.training?.filter(item => {
      const matchesProduct =
        this.selectedProduct === 'All' || item.product === this.selectedProduct;
      const matchesSearch =
        item.nameEnglish?.toLowerCase().includes(keyword);
      return matchesProduct && matchesSearch;
    }) || [];
  }

  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyFilter(product: string) {
    this.selectedProduct = product;
    this.applyCombinedFilter();
  }

  navigateToCreateTraining() {
    this.saveService.resetAll();
    this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/training-creation']);
  }
}