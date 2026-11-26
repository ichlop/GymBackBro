import 'package:flutter/material.dart';
import '../config/app_config.dart';

class AdminScheduleScreen extends StatefulWidget {
  const AdminScheduleScreen({Key? key}) : super(key: key);

  @override
  State<AdminScheduleScreen> createState() => _AdminScheduleScreenState();
}

class _AdminScheduleScreenState extends State<AdminScheduleScreen> {
  final List<String> _days = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];
  final List<String> _hours = ['08:00', '09:00', '10:00', '11:00', '12:00', '14:00', '15:00', '16:00', '17:00', '18:00', '19:00', '20:00'];

  late Map<String, Map<String, String>> _schedule;

  @override
  void initState() {
    super.initState();
    _initSchedule();
  }

  void _initSchedule() {
    _schedule = {};
    for (var day in _days) {
      _schedule[day] = {};
      for (var hour in _hours) {
        _schedule[day]![hour] = '';
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Edit Schedule'),
        backgroundColor: AppConfig.secondaryColor,
      ),
      body: SingleChildScrollView(
        child: SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Padding(
            padding: const EdgeInsets.all(AppConfig.paddingMedium),
            child: DataTable(
              columns: [
                const DataColumn(label: Text('Time')),
                ..._days.map((day) => DataColumn(label: Text(day))),
              ],
              rows: _hours.map((hour) {
                return DataRow(
                  cells: [
                    DataCell(Text(hour)),
                    ..._days.map((day) {
                      return DataCell(
                        Container(
                          width: 100,
                          padding: const EdgeInsets.all(4),
                          child: TextField(
                            initialValue: _schedule[day]![hour],
                            onChanged: (value) {
                              _schedule[day]![hour] = value;
                            },
                            decoration: InputDecoration(
                              border: OutlineInputBorder(
                                borderRadius: BorderRadius.circular(4),
                              ),
                              contentPadding: const EdgeInsets.symmetric(
                                horizontal: 4,
                                vertical: 8,
                              ),
                            ),
                            style: const TextStyle(fontSize: 12),
                          ),
                        ),
                      );
                    }),
                  ],
                );
              }).toList(),
            ),
          ),
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('Schedule saved successfully')),
          );
        },
        backgroundColor: AppConfig.primaryColor,
        child: const Icon(Icons.save),
      ),
    );
  }
}
