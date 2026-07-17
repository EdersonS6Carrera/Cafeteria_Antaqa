import { Component } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";
import { AuthService } from "../../core/auth.service";
import { Role } from "../../core/models";
import { reportError, toast } from "../../shared/alerts";

@Component({
  selector: "app-login",
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {
  roles: Array<{ name: Role; label: string; tip: string; user: string }> = [
    { name: "ADMINISTRADOR", label: "Admin", tip: "", user: "admin" },
    { name: "MESERO", label: "Mesero", tip: "", user: "mesero" },
    { name: "COCINA", label: "Cocina", tip: "", user: "cocina" },
    { name: "CAJERO", label: "Cajero", tip: "", user: "cajero" },
  ];
  selectedRole: Role = "ADMINISTRADOR";
  username = "admin";
  password = "admin123";
  showPassword = false;
  loading = false;

  constructor(
    private auth: AuthService,
    private router: Router,
  ) {}

  selectRole(role: Role): void {
    this.selectedRole = role;
    this.username = this.roles.find((item) => item.name === role)?.user ?? "";
  }

  submit(): void {
    this.loading = true;
    this.auth.login(this.username.trim(), this.password).subscribe({
      next: (session) => {
        toast(`Bienvenido, ${session.nombres}`);
        this.router.navigateByUrl(this.auth.homeByRole(session.rol));
      },
      error: (err) => {
        this.loading = false;
        reportError(err);
      },
    });
  }
}
