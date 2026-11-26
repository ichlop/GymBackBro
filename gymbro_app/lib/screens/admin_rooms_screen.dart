import 'package:flutter/material.dart';
import '../config/app_config.dart';

class AdminRoomsScreen extends StatefulWidget {
  const AdminRoomsScreen({Key? key}) : super(key: key);

  @override
  State<AdminRoomsScreen> createState() => _AdminRoomsScreenState();
}

class _AdminRoomsScreenState extends State<AdminRoomsScreen> {
  late TextEditingController _roomNameController;
  late TextEditingController _capacityController;
  late TextEditingController _descriptionController;

  final List<Map<String, dynamic>> _rooms = [
    {
      'name': 'Yoga Room',
      'capacity': 20,
      'description': 'Peaceful yoga studio',
    },
    {
      'name': 'Weight Room',
      'capacity': 30,
      'description': 'Heavy lifting area',
    },
  ];

  @override
  void initState() {
    super.initState();
    _roomNameController = TextEditingController();
    _capacityController = TextEditingController();
    _descriptionController = TextEditingController();
  }

  @override
  void dispose() {
    _roomNameController.dispose();
    _capacityController.dispose();
    _descriptionController.dispose();
    super.dispose();
  }

  void _addRoom() {
    if (_roomNameController.text.isEmpty || _capacityController.text.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Please fill required fields')),
      );
      return;
    }

    setState(() {
      _rooms.add({
        'name': _roomNameController.text,
        'capacity': int.parse(_capacityController.text),
        'description': _descriptionController.text,
      });
      _roomNameController.clear();
      _capacityController.clear();
      _descriptionController.clear();
    });

    Navigator.pop(context);
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Room added successfully')),
    );
  }

  void _deleteRoom(int index) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Delete Room'),
        content: const Text('Are you sure you want to delete this room?'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () {
              setState(() {
                _rooms.removeAt(index);
              });
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Room deleted')),
              );
            },
            child: const Text('Delete'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Manage Rooms'),
        backgroundColor: AppConfig.secondaryColor,
      ),
      body: _rooms.isEmpty
          ? const Center(
              child: Text('No rooms yet'),
            )
          : ListView.builder(
              padding: const EdgeInsets.all(AppConfig.paddingMedium),
              itemCount: _rooms.length,
              itemBuilder: (context, index) {
                final room = _rooms[index];
                return Card(
                  margin: const EdgeInsets.only(bottom: 12),
                  child: ListTile(
                    title: Text(room['name'] ?? ''),
                    subtitle: Text('Capacity: ${room['capacity']}'),
                    trailing: IconButton(
                      icon: const Icon(Icons.delete, color: AppConfig.dangerColor),
                      onPressed: () => _deleteRoom(index),
                    ),
                    onTap: () {
                      showDialog(
                        context: context,
                        builder: (context) => AlertDialog(
                          title: Text(room['name'] ?? ''),
                          content: Column(
                            mainAxisSize: MainAxisSize.min,
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text('Capacity: ${room['capacity']}'),
                              const SizedBox(height: 8),
                              Text('Description: ${room['description'] ?? 'N/A'}'),
                            ],
                          ),
                          actions: [
                            TextButton(
                              onPressed: () => Navigator.pop(context),
                              child: const Text('Close'),
                            ),
                          ],
                        ),
                      );
                    },
                  ),
                );
              },
            ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          showDialog(
            context: context,
            builder: (context) => AlertDialog(
              title: const Text('Add Room'),
              content: SingleChildScrollView(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    TextField(
                      controller: _roomNameController,
                      decoration: InputDecoration(
                        labelText: 'Room Name',
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                        ),
                      ),
                    ),
                    const SizedBox(height: 12),
                    TextField(
                      controller: _capacityController,
                      keyboardType: TextInputType.number,
                      decoration: InputDecoration(
                        labelText: 'Capacity',
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                        ),
                      ),
                    ),
                    const SizedBox(height: 12),
                    TextField(
                      controller: _descriptionController,
                      decoration: InputDecoration(
                        labelText: 'Description',
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(AppConfig.borderRadiusMedium),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              actions: [
                TextButton(
                  onPressed: () {
                    Navigator.pop(context);
                    _roomNameController.clear();
                    _capacityController.clear();
                    _descriptionController.clear();
                  },
                  child: const Text('Cancel'),
                ),
                TextButton(
                  onPressed: _addRoom,
                  child: const Text('Add'),
                ),
              ],
            ),
          );
        },
        backgroundColor: AppConfig.primaryColor,
        child: const Icon(Icons.add),
      ),
    );
  }
}
