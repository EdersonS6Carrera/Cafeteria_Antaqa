import { Component, OnInit } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ApiService } from "../../core/api.service";
import { Usuario } from "../../core/models";
import { reportError, toast } from "../../shared/alerts";

@Component({
  selector: "app-profile",
  standalone: true,
  imports: [FormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class ProfileComponent implements OnInit {
  profile?: Usuario;
  draft?: Usuario;
  editOpen = false;

  constructor(private api: ApiService) {}
  ngOnInit(): void {
    this.api
      .perfil()
      .subscribe({ next: (data) => (this.profile = data), error: reportError });
  }

  get initials(): string {
    return `${this.profile?.nombres?.[0] ?? ""}${this.profile?.apellidos?.[0] ?? ""}`.toUpperCase();
  }
  get draftInitials(): string {
    return (
      `${this.draft?.nombres?.[0] ?? ""}${this.draft?.apellidos?.[0] ?? ""}`.toUpperCase() ||
      "P"
    );
  }

  openEdit(): void {
    if (!this.profile) return;
    this.draft = { ...this.profile };
    this.editOpen = true;
  }

  closeEdit(): void {
    this.editOpen = false;
    this.draft = undefined;
  }

  save(): void {
    if (!this.draft) return;
    this.api.savePerfil(this.draft).subscribe({
      next: (data) => {
        this.profile = data;
        this.closeEdit();
        toast("Perfil actualizado");
      },
      error: reportError,
    });
  }
}
