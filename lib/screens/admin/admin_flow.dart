import 'package:flutter/material.dart';
import '../../data/school_data.dart';
import '../../utils/alerts.dart';
import '../auth/login_flow.dart';

class AdminDashboard extends StatelessWidget {
  const AdminDashboard({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Админ")),
      body: Padding(
        padding: const EdgeInsets.all(30),
        child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
          const Icon(Icons.admin_panel_settings, size: 80, color: Colors.yellow),
          const SizedBox(height: 50),
          SizedBox(width: double.infinity, child: ElevatedButton(
            onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => const AdminPendingScreen())), 
            child: const Text("ЗАЯВКИ НА РЕГИСТРАЦИЮ")
          )),
          const SizedBox(height: 20),
          TextButton(
            onPressed: () => Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen())), 
            child: const Text("ВЫХОД", style: TextStyle(color: Colors.yellow))
          )
        ]),
      ),
    );
  }
}

class AdminPendingScreen extends StatefulWidget {
  const AdminPendingScreen({super.key});
  @override State<AdminPendingScreen> createState() => _AdminPendingScreenState();
}

class _AdminPendingScreenState extends State<AdminPendingScreen> {
  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text("Ожидание")),
    body: SchoolData.pendingRequests.isEmpty 
      ? const Center(child: Text("Нет заявок", style: TextStyle(color: Colors.white)))
      : ListView.builder(
          padding: const EdgeInsets.all(20),
          itemCount: SchoolData.pendingRequests.length,
          itemBuilder: (c, i) => Container(
            margin: const EdgeInsets.only(bottom: 10),
            decoration: BoxDecoration(color: const Color(0xFF1E1E1E), borderRadius: BorderRadius.circular(20)),
            child: ListTile(
              title: Text(SchoolData.pendingRequests[i].fio, style: const TextStyle(color: Colors.white)),
              subtitle: Text(SchoolData.pendingRequests[i].role, style: const TextStyle(color: Colors.grey)),
              trailing: IconButton(
                icon: const Icon(Icons.check_circle, color: Colors.green, size: 30),
                onPressed: () {
                  setState(() {
                    var r = SchoolData.pendingRequests[i];
                    SchoolData.users[r.fio] = {'pass': r.password, 'role': r.role};
                    SchoolData.pendingRequests.removeAt(i);
                  });
                  showAlert(context, "Пользователь активирован");
                }
              ),
            ),
          ),
        ),
  );
}