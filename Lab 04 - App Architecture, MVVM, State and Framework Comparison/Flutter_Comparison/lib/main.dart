import 'package:flutter/material.dart';

void main() => runApp(const KissanFlutterApp());

class CropItem {
  final int id;
  final String name;
  final String urduName;
  final String season;
  final String district;
  final String advisory;

  const CropItem({
    required this.id,
    required this.name,
    required this.urduName,
    required this.season,
    required this.district,
    required this.advisory,
  });
}

const cropsData = <CropItem>[
  CropItem(
    id: 1,
    name: 'Wheat (Gandum)',
    urduName: 'گندم',
    season: 'Rabi',
    district: 'Multan',
    advisory: 'Irrigate at crown-root initiation (20–25 DAS).',
  ),
  CropItem(
    id: 2,
    name: 'Cotton (Kapas)',
    urduName: 'کپاس',
    season: 'Kharif',
    district: 'Khanewal',
    advisory: 'Scout 20 plants/acre early morning for whitefly.',
  ),
  CropItem(
    id: 3,
    name: 'Mango (Aam)',
    urduName: 'آم',
    season: 'Perennial',
    district: 'Shujabad',
    advisory: 'Clear fallen fruit weekly to reduce fruit fly.',
  ),
  CropItem(
    id: 4,
    name: 'Rice (Chawal)',
    urduName: 'چاول',
    season: 'Kharif',
    district: 'Bahawalpur',
    advisory: 'Maintain 2–3 inch standing water during tillering.',
  ),
  CropItem(
    id: 5,
    name: 'Sugarcane (Ganna)',
    urduName: 'گنا',
    season: 'Annual',
    district: 'Muzaffargarh',
    advisory: 'Earth up stalks to prevent monsoon lodging.',
  ),
];

class KissanFlutterApp extends StatelessWidget {
  const KissanFlutterApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Kissan Crops (Flutter)',
      theme: ThemeData(
        colorSchemeSeed: const Color(0xFF1B5E20),
        useMaterial3: true,
      ),
      home: const CropListPage(),
    );
  }
}

class CropListPage extends StatefulWidget {
  const CropListPage({super.key});

  @override
  State<CropListPage> createState() => _CropListPageState();
}

class _CropListPageState extends State<CropListPage> {
  String _selectedSeason = 'All';
  static const _seasons = ['All', 'Rabi', 'Kharif', 'Perennial', 'Annual'];

  @override
  Widget build(BuildContext context) {
    final visible = _selectedSeason == 'All'
        ? cropsData
        : cropsData.where((c) => c.season == _selectedSeason).toList();

    return Scaffold(
      appBar: AppBar(
        title: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Kissan Crops (Flutter)', style: TextStyle(fontWeight: FontWeight.bold)),
            Text('Lab 04 • Cross-Platform Comparison', style: TextStyle(fontSize: 11)),
          ],
        ),
        backgroundColor: Theme.of(context).colorScheme.primaryContainer,
      ),
      body: Column(
        children: [
          SizedBox(
            height: 58,
            child: ListView.separated(
              scrollDirection: Axis.horizontal,
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              itemCount: _seasons.length,
              separatorBuilder: (_, __) => const SizedBox(width: 8),
              itemBuilder: (context, index) {
                final s = _seasons[index];
                return FilterChip(
                  selected: _selectedSeason == s,
                  label: Text(s),
                  onSelected: (_) => setState(() => _selectedSeason = s),
                );
              },
            ),
          ),
          Expanded(
            child: ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: visible.length,
              separatorBuilder: (_, __) => const SizedBox(height: 10),
              itemBuilder: (context, index) {
                final c = visible[index];
                return Card(
                  elevation: 2,
                  shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
                  child: Padding(
                    padding: const EdgeInsets.all(14),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text(
                              c.name,
                              style: TextStyle(
                                fontSize: 16,
                                fontWeight: FontWeight.bold,
                                color: Theme.of(context).colorScheme.primary,
                              ),
                            ),
                            Container(
                              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                              decoration: BoxDecoration(
                                color: Theme.of(context).colorScheme.secondaryContainer,
                                borderRadius: BorderRadius.circular(8),
                              ),
                              child: Text(c.season, style: const TextStyle(fontSize: 11)),
                            ),
                          ],
                        ),
                        const SizedBox(height: 4),
                        Text('${c.urduName} • ${c.district}', style: const TextStyle(fontSize: 12)),
                        const SizedBox(height: 4),
                        Text(c.advisory),
                      ],
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
