import 'package:flutter/material.dart';
import '../../data/school_data.dart';
import '../../utils/alerts.dart';
import '../admin/admin_flow.dart';
import '../teacher/teacher_flow.dart';
import '../parent/parent_flow.dart';
import '../guard/guard_flow.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});
  @override State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _u = TextEditingController(), _p = TextEditingController();
  
  void _login() {
    final l = _u.text.trim();
    if (SchoolData.users.containsKey(l) && SchoolData.users[l]!['pass'] == _p.text) {
      final r = SchoolData.users[l]!['role'];
      Widget n;
      if (r == 'Админ') n = const AdminDashboard();
      else if (r == 'Учитель') n = TeacherDashboard(fio: l);
      else if (r == 'Родитель') n = ParentDashboard(fio: l);
      else n = GuardDashboard(fio: l);
      Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => n));
    } else {
      showAlert(context, "Ошибка входа");
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(40),
          child: Column(children: [
            const Icon(Icons.lock_person, size: 80, color: Colors.yellow),
            const SizedBox(height: 40),
            TextField(controller: _u, decoration: const InputDecoration(labelText: "Логин")),
            const SizedBox(height: 15),
            TextField(controller: _p, obscureText: true, decoration: const InputDecoration(labelText: "Пароль")),
            const SizedBox(height: 30),
            SizedBox(width: double.infinity, child: ElevatedButton(onPressed: _login, child: const Text("ВОЙТИ"))),
            TextButton(
              onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => const RoleSelect())),
              child: const Text("РЕГИСТРАЦИЯ", style: TextStyle(color: Colors.yellow))
            )
          ]),
        ),
      ),
    );
  }
}

class RoleSelect extends StatelessWidget {
  const RoleSelect({super.key});
  @override 
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text("Роль")), 
    body: Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center, 
        children: ["Родитель", "Учитель", "Охрана"].map((r) => Padding(
          padding: const EdgeInsets.all(10), 
          child: SizedBox(
            width: 250, 
            child: ElevatedButton(
              onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => RegForm(role: r))), 
              child: Text(r)
            )
          )
        )).toList()
      )
    )
  );
}

class RegForm extends StatelessWidget {
  final String role;
  final _u = TextEditingController(), _p = TextEditingController(), _c = TextEditingController();
  RegForm({super.key, required this.role});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(role)),
      body: Padding(
        padding: const EdgeInsets.all(30),
        child: Column(children: [
          TextField(controller: _u, decoration: const InputDecoration(labelText: "ФИО")),
          const SizedBox(height: 15),
          TextField(controller: _p, decoration: const InputDecoration(labelText: "Пароль")),
          if (role == 'Родитель') ...[
            const SizedBox(height: 15),
            TextField(controller: _c, decoration: const InputDecoration(labelText: "Код учителя"))
          ],
          const Spacer(),
          SizedBox(width: double.infinity, child: ElevatedButton(
            onPressed: () {
              final f = _u.text.trim();
              if (role == 'Родитель') {
if (SchoolData.codeToTeacher.containsKey(_c.text)) {
                  SchoolData.users[f] = {'pass': _p.text, 'role': 'Родитель'};
                  SchoolData.parentToTeacherLink[f] = SchoolData.codeToTeacher[_c.text]!;
                  SchoolData.codeToTeacher.remove(_c.text);
                  Navigator.popUntil(context, (r) => r.isFirst);
                  showAlert(context, "Успешно!");
                } else {
                  showAlert(context, "Неверный код");
                }
              } else {
                SchoolData.pendingRequests.add(PendingUser(fio: f, password: _p.text, role: role));
                Navigator.popUntil(context, (r) => r.isFirst);
                showAlert(context, "Ожидайте подтверждения");
              }
            },
            child: const Text("ОТПРАВИТЬ")
          ))
        ]),
      ),
    );
  }
}