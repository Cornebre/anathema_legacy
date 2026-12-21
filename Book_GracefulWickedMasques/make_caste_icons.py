#!/usr/bin/env python3
"""Builds the Fair Folk caste icons from the Grace icons in icon_sources/.

Commoner castes show their Grace; noble castes show the ascendant Grace in front
of the shadowed Grace in its minor form, both centred. Run from this folder: python3 make_caste_icons.py
Needs Pillow. Writes resources/icons/FairFolkButton<Caste>SecondEdition{16,100}.png
"""
from PIL import Image
import os

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, 'icon_sources')
OUT = os.path.join(HERE, 'resources', 'icons')

GRACE_OF = {'Diplomat': 'Staff', 'Entertainer': 'Cup', 'Warrior': 'Sword', 'Worker': 'Ring', 'Guide': 'Way'}
# noble caste: (ascendant, shadowed)
NOBLES = {
    'Courtier': ('Diplomat', 'Entertainer'), 'ImperialRaksha': ('Diplomat', 'Warrior'), 'Scribe': ('Diplomat', 'Worker'),
    'Luminary': ('Entertainer', 'Diplomat'), 'Eshu': ('Entertainer', 'Warrior'), 'OrnamentalRaksha': ('Entertainer', 'Worker'),
    'Anarch': ('Warrior', 'Diplomat'), 'Xia': ('Warrior', 'Entertainer'), 'Cataphract': ('Warrior', 'Worker'),
    'Panjandrum': ('Worker', 'Diplomat'), 'Artisan': ('Worker', 'Entertainer'), 'Strategos': ('Worker', 'Warrior'),
    'Harbinger': ('Guide', 'Diplomat'), 'Vagabond': ('Guide', 'Entertainer'), 'Nomad': ('Guide', 'Warrior'), 'Ferryman': ('Guide', 'Worker'),
    'Herald': ('Diplomat', 'Guide'), 'Skald': ('Entertainer', 'Guide'), 'Dragoon': ('Warrior', 'Guide'), 'Attendant': ('Worker', 'Guide'),
}
FRONT_SIZE = 60   # of 100 pixels
BACK_SIZE = 96


def load(grace, minor=False):
    name = grace + ('-Minor' if minor else '') + '.png'
    image = Image.open(os.path.join(SRC, name)).convert('RGBA')
    box = image.getchannel('A').getbbox()
    return image.crop(box)


def fit(image, size):
    scale = size / max(image.size)
    return image.resize((max(1, round(image.width * scale)), max(1, round(image.height * scale))), Image.LANCZOS)


def single(grace):
    canvas = Image.new('RGBA', (100, 100), (0, 0, 0, 0))
    icon = fit(load(grace), 96)
    canvas.alpha_composite(icon, ((100 - icon.width) // 2, (100 - icon.height) // 2))
    return canvas


def combined(front, back):
    """Both Graces centred on the same point, the minor one large and behind, the standard one smaller in front."""
    canvas = Image.new('RGBA', (100, 100), (0, 0, 0, 0))
    for image, size in ((fit(load(back, minor=True), BACK_SIZE), BACK_SIZE), (fit(load(front), FRONT_SIZE), FRONT_SIZE)):
        canvas.alpha_composite(image, ((100 - image.width) // 2, (100 - image.height) // 2))
    return canvas


def save(caste, image):
    base = os.path.join(OUT, 'FairFolkButton%sSecondEdition' % caste)
    image.save(base + '100.png')
    image.resize((16, 16), Image.LANCZOS).save(base + '16.png')


for caste, grace in GRACE_OF.items():
    save(caste, single(grace))
for caste, (ascendant, shadowed) in NOBLES.items():
    save(caste, combined(GRACE_OF[ascendant], GRACE_OF[shadowed]))
print('wrote %d caste icons' % (len(GRACE_OF) + len(NOBLES)))
