select id -- not null
from hotels
where id = :id
for update
