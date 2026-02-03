import 'package:flutter/material.dart';
import '../../data/school_data.dart';
import '../../utils/alerts.dart';

class ProfileScreen extends StatefulWidget {
  final String userLog;
  final String role;
  const ProfileScreen({super.key, required this.userLog, required this.role});
  @override State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  bool _isEditing = false;
  
  final _fio = TextEditingController(), _birth = TextEditingController();
  final _ser = TextEditingController(), _num = TextEditingController();
  final _addr = TextEditingController(), _fioC = TextEditingController(), _birthC = TextEditingController();
  final _school = TextEditingController(), _campus = TextEditingController();

  @override
  void initState() {
    super.initState();
    var d = SchoolData.userProfiles[widget.userLog];
    _fio.text = d?['fio'] ?? widget.userLog;
    if (d != null) {
      _birth.text = d['birth'] ?? ''; _ser.text = d['ser'] ?? ''; _num.text = d['num'] ?? '';
      _addr.text = d['addr'] ?? ''; _fioC.text = d['fioC'] ?? ''; _birthC.text = d['birthC'] ?? '';
      _school.text = d['school'] ?? ''; _campus.text = d['campus'] ?? '';
    }
  }

  @override
  Widget build(BuildContext context) {
    bool hasData = SchoolData.userProfiles.containsKey(widget.userLog);
    bool isStaff = (widget.role == 'Учитель' || widget.role == 'Охрана');

    return Scaffold(
      appBar: AppBar(title: const Text("Мои данные")),
      body: Stack(children: [
        SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 30, vertical: 20),
          child: Column(children: [
            _buildField("ФИО", _fio),
            const SizedBox(height: 15),
            _buildField("Дата рождения", _birth),
            const SizedBox(height: 25),
            const Center(child: Text("Паспорт", style: TextStyle(color: Colors.yellow, fontWeight: FontWeight.bold))),
            const SizedBox(height: 15),
            Row(children: [
              Expanded(child: _buildField("Серия", _ser)),
              const SizedBox(width: 15),
              Expanded(child: _buildField("Номер", _num)),
            ]),
            
            if (isStaff) ...[
              const SizedBox(height: 25),
              const Center(child: Text("Место работы", style: TextStyle(color: Colors.yellow, fontWeight: FontWeight.bold))),
              const SizedBox(height: 15),
              _buildField("Школа (№ или название)", _school),
              const SizedBox(height: 15),
              _buildField("Корпус", _campus),
            ],

            if (widget.role == 'Родитель') ...[
              const SizedBox(height: 15),
              _buildField("ФИО ребенка", _fioC),
              const SizedBox(height: 15),
              _buildField("Дата рождения ребенка", _birthC),
              const SizedBox(height: 15),
              _buildField("Место проживания", _addr),
            ],

            const SizedBox(height: 40),
            
            if (!_isEditing && hasData) const SizedBox(height: 60) else
            SizedBox(width: double.infinity, child: ElevatedButton(onPressed: () {
              setState(() {
                SchoolData.userProfiles[widget.userLog] = {
                  'fio': _fio.text, 'birth': _birth.text, 'ser': _ser.text, 'num': _num.text,
                  'addr': _addr.text, 'fioC': _fioC.text, 'birthC': _birthC.text,
                  'school': _school.text, 'campus': _campus.text 
                };
                _isEditing = false;
              });
              showAlert(context, "Данные сохранены!");
            }, child: const Text("СОХРАНИТЬ ДАННЫЕ"))),
          ]),
        ),
        if (hasData && !_isEditing) Positioned(left: 20, bottom: 20, child: TextButton.icon(onPressed: () => setState(() => _isEditing = true), icon: const Icon(Icons.edit, size: 16, color: Colors.yellow), label: const Text("Редактировать", style: TextStyle(color: Colors.yellow))))
      ]),
    );
  }
Widget _buildField(String label, TextEditingController ctrl) {
    if (_isEditing || !SchoolData.userProfiles.containsKey(widget.userLog)) {
      return TextField(controller: ctrl, decoration: InputDecoration(labelText: label));
    }
    return Container(
      width: double.infinity, padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 15),
      decoration: BoxDecoration(color: const Color(0xFF1E1E1E), borderRadius: BorderRadius.circular(15)),
      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(label, style: const TextStyle(color: Colors.yellow, fontSize: 10)),
        const SizedBox(height: 4),
        Text(ctrl.text.isEmpty ? "—" : ctrl.text, style: const TextStyle(fontSize: 16, color: Colors.white)),
      ]),
    );
  }
}